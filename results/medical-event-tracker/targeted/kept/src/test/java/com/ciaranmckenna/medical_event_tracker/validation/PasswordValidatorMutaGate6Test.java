package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate6Test {

    @Test
    void missingDigitRecordsConstraintViolationMessage() {
        List<String> templates = new ArrayList<>();
        List<String> calls = new ArrayList<>();

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (proxy, method, args) -> {
                            if (method.getName().equals("addConstraintViolation")) {
                                calls.add("add");
                            }
                            return null;
                        });

        ConstraintValidatorContext context =
                (ConstraintValidatorContext) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.class},
                        (proxy, method, args) -> {
                            switch (method.getName()) {
                                case "disableDefaultConstraintViolation":
                                    calls.add("disable");
                                    return null;
                                case "buildConstraintViolationWithTemplate":
                                    templates.add((String) args[0]);
                                    return builder;
                                default:
                                    return null;
                            }
                        });

        PasswordValidator validator = new PasswordValidator();
        boolean result = validator.isValid("Password!", context);

        assertFalse(result);
        assertEquals(List.of("Password must contain at least one digit"), templates);
        assertTrue(calls.contains("disable"));
        assertTrue(calls.contains("add"));
    }
}
