package com.lari.razorpaybackend.payment.service.impl;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.UUID;

import com.lari.razorpaybackend.common.enums.PaymentEvent;
import com.lari.razorpaybackend.payment.statemachine.PaymentTransitionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lari.razorpaybackend.common.constant.ResourceName;
import com.lari.razorpaybackend.common.enums.OrderStatus;
import com.lari.razorpaybackend.common.enums.PaymentStatus;
import com.lari.razorpaybackend.common.exception.BusinessRuleViolationException;
import com.lari.razorpaybackend.common.exception.ResourceNotFoundException;
import com.lari.razorpaybackend.common.exception.handler.ErrorCode;
import com.lari.razorpaybackend.payment.dto.request.PaymentInitRequest;
import com.lari.razorpaybackend.payment.dto.response.PaymentResponse;
import com.lari.razorpaybackend.payment.entity.OrderRecord;
import com.lari.razorpaybackend.payment.entity.Payment;
import com.lari.razorpaybackend.payment.gateway.PaymentGatewayRouter;
import com.lari.razorpaybackend.payment.gateway.dto.PaymentRequest;
import com.lari.razorpaybackend.payment.gateway.dto.PaymentResult;
import com.lari.razorpaybackend.payment.mapper.PaymentMapper;
import com.lari.razorpaybackend.payment.repository.OrderRepository;
import com.lari.razorpaybackend.payment.repository.PaymentRepository;
import com.lari.razorpaybackend.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;

    @Override
    @Transactional
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.NOT_FOUND,
                        ResourceName.ORDER,
                        "orderId",
                        request.orderId().toString()));

        if (orderRecord.getStatus() != OrderStatus.CREATED && orderRecord.getStatus() != OrderStatus.ATTEMPTED) {
            throw new BusinessRuleViolationException(ErrorCode.ORDER_NOT_PAYABLE, MessageFormat.format(
                    ErrorCode.ORDER_NOT_PAYABLE.getDescription(), orderRecord.getStatus().name()));
        }

        orderRecord.setStatus(OrderStatus.ATTEMPTED);
        orderRecord.setAttempts(orderRecord.getAttempts() + 1);

        Payment payment = Payment.builder()
                .order(orderRecord)
                .merchantId(merchantId)
                .amount(orderRecord.getAmount())
                .status(PaymentStatus.CREATED)
                .method(request.method())
                .methodDetails(request.methodDetails())
                .idempotencyKey(UUID.randomUUID().toString())
                .build();

        payment = paymentRepository.save(payment);
        PaymentRequest paymentRequest = new PaymentRequest(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getMerchantId(),
                payment.getAmount(),
                request.method(),
                request.methodDetails());

        paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_ATTEMPT);
        PaymentResult result = paymentGatewayRouter.initiate(paymentRequest);

        switch (result) {
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationRef());
            case PaymentResult.Failure failure -> {
                log.error("Payment failed: {}", result);
                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Success success -> {
                log.warn("Invalid state: Payment should not be successful at initiation stage. " +
                        "PaymentId: {}, Result: {}", payment.getId(), result);
                return null;
            }
        }

        paymentRepository.save(payment);
        orderRepository.save(orderRecord);

        // TODO: Publish an event via Kafka to notify other services about the payment initiation

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.NOT_FOUND,
                        ResourceName.PAYMENT,
                        "paymentId",
                        paymentId.toString()));

        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);

        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

        if (paymentResult instanceof PaymentResult.Success) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment captured, paymentId: {}", paymentId);
        } else if (paymentResult instanceof PaymentResult.Failure failure) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.errorDescription());
            log.error("Payment capture failed: {}", failure);
        }

        payment = paymentRepository.save(payment);

        // TODO: Publish an event via Kafka to notify other services about the payment capture

        return paymentMapper.toResponse(payment);
    }

    @Override
    public void resolveAuthorization(UUID paymentId, boolean approve, String bankRef, String errorCode, String errorDescription) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.NOT_FOUND,
                        ResourceName.PAYMENT,
                        "paymentId",
                        paymentId.toString()));

        if (payment.getStatus() != PaymentStatus.AUTHORIZING) {
            log.warn("Payment is not in AUTHORIZING state, paymentId: {}, currentStatus: {}",
                    paymentId, payment.getStatus());
            return;
        }

        OrderRecord orderRecord = payment.getOrder();

        if (approve) {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());
            log.info("Payment authorized successfully, paymentId: {}", paymentId);

            // Auto capture the payment after successful authorization
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

            if (paymentResult instanceof PaymentResult.Success) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(LocalDateTime.now());
                log.info("Payment captured after authorization, paymentId: {}", paymentId);
            } else if (paymentResult instanceof PaymentResult.Failure(String code, String description)) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(code);
                payment.setErrorDescription(description);
                log.error("Payment capture failed after authorization, paymentId: {}, errorCode: {}, errorDescription: {}",
                        paymentId, code, description);
            }
        } else {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
            log.error("Payment authorization failed, paymentId: {}, errorCode: {}, errorDescription: {}",
                    paymentId, errorCode, errorDescription);
        }

        paymentRepository.save(payment);
        orderRepository.save(orderRecord);

        // TODO: Publish an outbox event via Kafka to notify other services about the payment authorization resolution
    }
}
