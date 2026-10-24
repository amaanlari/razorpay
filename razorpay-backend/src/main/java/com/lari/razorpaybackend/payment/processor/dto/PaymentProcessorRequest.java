package com.lari.razorpaybackend.payment.processor.dto;

import java.util.Map;
import java.util.UUID;

import com.lari.razorpaybackend.common.entity.Money;
import com.lari.razorpaybackend.common.enums.PaymentMethod;

public record PaymentProcessorRequest(
        UUID processingId,
        UUID paymentId,
        PaymentMethod method,
        Money amount,
        String pan,
        String expiry,
        Map<String, Object> methodDetails
) {

    public static PaymentProcessorRequest card(
            UUID paymentId, String pan, String expiry, Money amount, Map<String, Object> methodDetails
    ) {
        return new PaymentProcessorRequest(UUID.randomUUID(), paymentId, PaymentMethod.CARD, amount, pan, expiry, methodDetails);
    }

    public static PaymentProcessorRequest nonCard(UUID paymentId, PaymentMethod method, Money amount, Map<String, Object> methodDetails
    ) {
        return new PaymentProcessorRequest(UUID.randomUUID(), paymentId, method, amount, null, null, methodDetails);
    }
}
