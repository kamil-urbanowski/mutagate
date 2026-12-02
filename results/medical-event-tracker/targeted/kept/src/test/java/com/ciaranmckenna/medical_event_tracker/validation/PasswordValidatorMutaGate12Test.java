package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate12Test {

    @Test
    void passwordWithoutDigitIsRejectedWithDigitMessage() {
        List<String> messages = new ArrayList<>();
        ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        InvocationHandler builderHandler = (proxy, method, args) -> {
            if (method.getName().equals("addConstraintViolation")) {
                return contextHolder[0];
            }
            return null;
        };
        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        builderHandler);

        InvocationHandler contextHandler = (proxy, method, args) -> {
            if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                messages.add((String) args[0]);
                return builder;
            }
            return null;
        };
        contextHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                contextHandler);

        PasswordValidator validator = new PasswordValidator();

        boolean result = validator.isValid("Abcdefgh!", contextHolder[0]);

        assertFalse(result);
        assertEquals(List.of("Password must contain at least one digit"), messages);
    }
}
