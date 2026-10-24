package com.lari.razorpaybackend.payment.processor.strategy;

import com.lari.razorpaybackend.common.util.RandomizerUtil;
import com.lari.razorpaybackend.payment.processor.PaymentProcessor;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorRequest;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorResponse;

public class UpiPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String VPA_CODE_FAIL = "VPA_CODE_FAIL";

        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("vpa").toString() : null;

        // simulate a failure for a specific bank code
        if (VPA_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("UPI_REJECTED",
                    "Bank rejected the transaction registration");
        }

        String processorReference = "UPI_PROCESSOR_" + RandomizerUtil.randomBase64(16);

        String redirectUrl = "https://bank.com/redirect?processorReference=" + processorReference;

        return new PaymentProcessorResponse.Success(processorReference, redirectUrl);
    }
}
