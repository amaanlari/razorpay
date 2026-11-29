package com.lari.razorpaybackend.payment.processor.strategy;

import com.lari.razorpaybackend.common.util.RandomizerUtil;
import com.lari.razorpaybackend.payment.processor.PaymentProcessor;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorRequest;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NetBankingPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("bank").toString() : null;

        // simulate a failure for a specific bank code
        if (BANK_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("BANK_REJECTED",
                    "Bank rejected the transaction registration");
        }

        String processorReference = "NBK_PROCESSOR_" + RandomizerUtil.randomBase64(16);

        return new PaymentProcessorResponse.Pending(processorReference);
    }
}
