package com.lari.razorpaybackend.vault.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = FutureOrPresentYearValidator.class)
public @interface FutureOrPresentYear {
    String message() default "{validation.currentOrFutureYear}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
