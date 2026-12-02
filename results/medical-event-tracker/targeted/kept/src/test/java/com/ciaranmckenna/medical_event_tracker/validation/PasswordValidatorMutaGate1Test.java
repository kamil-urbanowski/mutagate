package com.ciaranmckenna.medical_event_tracker.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PasswordValidatorMutaGate1Test {

    @Test
    void invalidPasswordDisablesDefaultViolationBeforeBuildingCustomOne() {
        List<String> calls = new ArrayList<>();

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[]{ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (proxy, method, args) -> {
                            calls.add(method.getName());
                            return null;
                        });

        ConstraintValidatorContext context =
                (ConstraintValidatorContext) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[]{ConstraintValidatorContext.class},
                        (proxy, method, args) -> {
                            if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                                calls.add("build:" + args[0]);
                                return builder;
                            }
                            calls.add(method.getName());
                            return null;
                        });

        PasswordValidator validator = new PasswordValidator();
        boolean result = validator.isValid("Ab1!", context);

        assertFalse(result);
        assertEquals(
                List.of(
                        "disableDefaultConstraintViolation",
                        "build:Password must be at least 8 characters long",
                        "addConstraintViolation"),
                calls);
    }
}
