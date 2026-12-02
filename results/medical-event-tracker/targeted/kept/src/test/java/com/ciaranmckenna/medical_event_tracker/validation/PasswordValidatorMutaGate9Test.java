package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate9Test {

    @Test
    void shortPasswordIsRejectedWithLengthMessage() {
        List<String> messages = new ArrayList<>();
        ClassLoader loader = getClass().getClassLoader();

        ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        loader,
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (proxy, method, args) -> {
                            if (method.getName().equals("addConstraintViolation")) {
                                return contextHolder[0];
                            }
                            return null;
                        });

        contextHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                loader,
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                        messages.add((String) args[0]);
                        return builder;
                    }
                    return null;
                });

        PasswordValidator validator = new PasswordValidator();

        // Has uppercase, lowercase, digit and special char, but only 7 characters long
        boolean result = validator.isValid("Abcde1!", contextHolder[0]);

        assertFalse(result);
        assertEquals(List.of("Password must be at least 8 characters long"), messages);
    }
}
