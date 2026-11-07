package com.lari.razorpaybackend.vault.dto.response;

import com.lari.razorpaybackend.common.enums.CardBrand;

public record TokenizeResponse(
        String token,
        String lastFour,
        CardBrand brand,
        Integer expiryMonth,
        Integer expiryYear
) {
}
