package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate13Test {

    private static ConstraintValidatorContext newContext(List<String> messages) {
        ClassLoader loader = PasswordValidatorMutaGate13Test.class.getClassLoader();
        ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        InvocationHandler builderHandler = (proxy, method, args) -> {
            if (method.getName().equals("addConstraintViolation")) {
                return contextHolder[0];
            }
            return null;
        };
        Object builder = Proxy.newProxyInstance(
                loader,
                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                builderHandler);

        InvocationHandler contextHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "buildConstraintViolationWithTemplate":
                    messages.add((String) args[0]);
                    return builder;
                default:
                    return null;
            }
        };
        contextHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                loader, new Class<?>[] {ConstraintValidatorContext.class}, contextHandler);
        return contextHolder[0];
    }

    @Test
    void passwordWithoutSpecialCharacterIsRejectedAndValidOneAccepted() {
        PasswordValidator validator = new PasswordValidator();

        List<String> messages = new ArrayList<>();
        boolean result = validator.isValid("Password1", newContext(messages));

        assertFalse(result);
        assertEquals(1, messages.size());
        assertEquals("Password must contain at least one special character", messages.get(0));

        List<String> validMessages = new ArrayList<>();
        assertTrue(validator.isValid("Password1!", newContext(validMessages)));
        assertTrue(validMessages.isEmpty());
    }
}
