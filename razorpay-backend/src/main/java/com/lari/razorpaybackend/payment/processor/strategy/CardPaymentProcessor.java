package com.lari.razorpaybackend.payment.processor.strategy;

import com.lari.razorpaybackend.common.util.RandomizerUtil;
import com.lari.razorpaybackend.payment.processor.PaymentProcessor;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorRequest;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {
    public static final String PAN_CARD_DECLINED = "40000000000000002";
    public static final String PAN_CARD_EXPIRED = "40000000000000069";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        String pan = request.pan();

        if (pan.equals(PAN_CARD_DECLINED)) {
            log.warn("Card declined for PAN: {}", pan);
            return new PaymentProcessorResponse.Failure("CARD_DECLINED", "Card was declined");
        }
        if (pan.equals(PAN_CARD_EXPIRED)) {
            log.warn("Card expired for PAN: {}", pan);
            return new PaymentProcessorResponse.Failure("CARD_EXPIRED", "Card has expired");
        }

        String processorReference = "CARD_PROCESSOR_" + RandomizerUtil.randomBase64(16);

        return new PaymentProcessorResponse.Pending(processorReference);
    }
}
