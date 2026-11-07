package com.lari.razorpaybackend.vault.dto.request;

import com.lari.razorpaybackend.vault.validation.FutureOrPresentMonth;
import com.lari.razorpaybackend.vault.validation.FutureOrPresentYear;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

public record TokenizeRequest(
        @NotBlank(message = "PAN is required")
        @LuhnCheck(message = "Invalid PAN number")
        @Pattern(regexp = "^[0-9]{13,19}$", message = "PAN must be a 13-19 digit number")
        String pan,

        @NotNull(message = "Expiry month is required")
        @FutureOrPresentMonth
        Integer expiryMonth,

        @NotNull(message = "Expiry year is required")
        @FutureOrPresentYear
        Integer expiryYear,

        @NotBlank(message = "CVV is required")
        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV must be a 3-4 digit number")
        String cvv,

        UUID customerId,

        @Size(min = 3, message = "Cardholder name must be at least 3 characters long")
        String cardHolderName
) {
}
