package com.lari.razorpaybackend.vault.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.YearMonth;

public class FutureOrPresentMonthValidator implements ConstraintValidator<FutureOrPresentMonth, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        int currentMonth = YearMonth.now().getMonthValue();
        return value >= currentMonth;
    }
}
