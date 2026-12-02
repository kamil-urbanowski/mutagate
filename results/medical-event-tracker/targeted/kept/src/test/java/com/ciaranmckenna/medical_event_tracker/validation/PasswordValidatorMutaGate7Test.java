package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate7Test {

    @Test
    void missingSpecialCharacterRegistersConstraintViolation() {
        List<String> templates = new ArrayList<>();
        List<String> events = new ArrayList<>();
        ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (proxy, method, args) -> {
                            if (method.getName().equals("addConstraintViolation")) {
                                events.add("added");
                                return contextHolder[0];
                            }
                            return null;
                        });

        contextHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "disableDefaultConstraintViolation":
                            events.add("disabled");
                            return null;
                        case "buildConstraintViolationWithTemplate":
                            templates.add((String) args[0]);
                            return builder;
                        default:
                            return null;
                    }
                });

        PasswordValidator validator = new PasswordValidator();
        boolean result = validator.isValid("Abcdefg1", contextHolder[0]);

        assertFalse(result);
        assertEquals(List.of("Password must contain at least one special character"), templates);
        assertEquals(List.of("disabled", "added"), events);
    }
}
