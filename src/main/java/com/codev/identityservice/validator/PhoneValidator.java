package com.codev.identityservice.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneValidator implements ConstraintValidator<PhoneConstraint, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Allow null values, phone is optional
        if (value == null) {
            return true;
        }
        return value.matches("^[0-9]{10,15}$");
    }
}
