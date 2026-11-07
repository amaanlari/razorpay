package com.lari.razorpaybackend.vault.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = FutureOrPresentMonthValidator.class)
public @interface FutureOrPresentMonth {
    String message() default "{validation.currentOrFutureMonth}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
