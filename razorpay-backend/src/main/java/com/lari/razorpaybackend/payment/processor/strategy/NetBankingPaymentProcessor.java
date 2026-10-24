package com.lari.razorpaybackend.payment.processor.strategy;

import com.lari.razorpaybackend.common.util.RandomizerUtil;
import com.lari.razorpaybackend.payment.processor.PaymentProcessor;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorRequest;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorResponse;

public class NetBankingPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("BANK").toString() : null;

        // simulate a failure for a specific bank code
        if (BANK_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("BANK_REJECTED",
                    "Bank rejected the transaction registration");
        }

        String processorReference = "NBK_PROCESSOR_" + RandomizerUtil.randomBase64(16);

        String redirectUrl = "https://bank.com/redirect?processorReference=" + processorReference;

        return new PaymentProcessorResponse.Success(processorReference, redirectUrl);
    }
}
