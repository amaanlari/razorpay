package com.lari.razorpaybackend.payment.statemachine;

import com.lari.razorpaybackend.common.enums.PaymentActor;
import com.lari.razorpaybackend.common.enums.PaymentEvent;
import com.lari.razorpaybackend.common.enums.PaymentStatus;
import com.lari.razorpaybackend.payment.entity.Payment;
import com.lari.razorpaybackend.payment.entity.PaymentTransitionLog;
import com.lari.razorpaybackend.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent) {
        PaymentStatus next = paymentStateMachine.transition(payment.getStatus(), paymentEvent);

        PaymentTransitionLog paymentTransitionLog = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getStatus())
                .eventType(paymentEvent)
                .toStatus(next)
                .actor(PaymentActor.SYSTEM) // TODO: fetch merchant context from security context to identify the actor
                .occuredAt(LocalDateTime.now())
                .build();

        payment.setStatus(next);
        paymentTransitionLogRepository.save(paymentTransitionLog);
        return next;
    }
}
