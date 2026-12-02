package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate10Test {

    private static class Recorder {
        final List<String> templates = new ArrayList<>();
        ConstraintValidatorContext context;

        Recorder() {
            InvocationHandler builderHandler = (proxy, method, args) -> {
                if (method.getName().equals("addConstraintViolation")) {
                    return context;
                }
                return null;
            };
            Object builder = Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                    builderHandler);
            InvocationHandler contextHandler = (proxy, method, args) -> {
                if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                    templates.add((String) args[0]);
                    return builder;
                }
                return null;
            };
            context = (ConstraintValidatorContext) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[] {ConstraintValidatorContext.class},
                    contextHandler);
        }
    }

    @Test
    void passwordWithoutUppercaseIsRejectedWithUppercaseMessage() {
        PasswordValidator validator = new PasswordValidator();
        Recorder recorder = new Recorder();

        boolean result = validator.isValid("lowercase1!", recorder.context);

        assertFalse(result);
        assertEquals(List.of("Password must contain at least one uppercase letter"), recorder.templates);
    }
}
