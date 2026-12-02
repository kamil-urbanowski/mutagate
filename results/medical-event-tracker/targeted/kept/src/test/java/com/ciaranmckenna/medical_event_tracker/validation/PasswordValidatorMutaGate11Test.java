package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate11Test {

    @Test
    void passwordWithoutLowercaseLetterIsRejectedWithLowercaseMessage() {
        List<String> messages = new ArrayList<>();

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (proxy, method, args) -> null);

        ConstraintValidatorContext context = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                        messages.add((String) args[0]);
                        return Proxy.newProxyInstance(
                                getClass().getClassLoader(),
                                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                                (p, m, a) -> m.getName().equals("addConstraintViolation") ? context(messages) : null);
                    }
                    return null;
                });

        PasswordValidator validator = new PasswordValidator();

        // Long enough, has uppercase, digit and special char, but no lowercase letter
        boolean result = validator.isValid("ABCDEFG1!", context);

        assertFalse(result);
        assertEquals(List.of("Password must contain at least one lowercase letter"), messages);
    }

    private static ConstraintValidatorContext context(List<String> messages) {
        return null;
    }
}
