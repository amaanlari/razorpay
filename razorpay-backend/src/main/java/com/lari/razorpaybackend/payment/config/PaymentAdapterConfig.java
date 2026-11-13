package com.lari.razorpaybackend.payment.config;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lari.razorpaybackend.common.enums.PaymentMethod;
import com.lari.razorpaybackend.payment.gateway.PaymentAdapter;
import com.lari.razorpaybackend.payment.gateway.adapter.CardPaymentAdapter;
import com.lari.razorpaybackend.payment.gateway.adapter.NetBankingAdapter;
import com.lari.razorpaybackend.payment.gateway.adapter.UpiPaymentAdapter;

@Configuration
@RequiredArgsConstructor
public class PaymentAdapterConfig {

    private final NetBankingAdapter netBankingAdapter;
    private final UpiPaymentAdapter upiPaymentAdapter;
    private final CardPaymentAdapter cardPaymentAdapter;

    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapterMap() {
        return Map.of(
                PaymentMethod.CARD, cardPaymentAdapter,
                PaymentMethod.UPI, upiPaymentAdapter,
                PaymentMethod.NETBANKING, netBankingAdapter
        );
    }
}
