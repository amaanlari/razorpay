package com.lari.razorpaybackend.vault.service;

import com.lari.razorpaybackend.common.entity.Money;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorResponse;
import com.lari.razorpaybackend.vault.dto.request.TokenizeRequest;
import com.lari.razorpaybackend.vault.dto.response.TokenizeResponse;

import java.util.Map;
import java.util.UUID;

public interface VaultService {

    TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
