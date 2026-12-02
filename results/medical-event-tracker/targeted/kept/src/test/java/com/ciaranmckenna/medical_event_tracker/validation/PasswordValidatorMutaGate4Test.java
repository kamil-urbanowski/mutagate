package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate4Test {

    @Test
    void missingUppercaseRegistersConstraintViolationWithMessage() {
        List<String> calls = new ArrayList<>();
        ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        Object builder = Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("addConstraintViolation")) {
                        calls.add("add");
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
                            calls.add("disable");
                            return null;
                        case "buildConstraintViolationWithTemplate":
                            calls.add("template:" + args[0]);
                            return builder;
                        default:
                            return null;
                    }
                });

        PasswordValidator validator = new PasswordValidator();
        boolean result = validator.isValid("lowercase1!", contextHolder[0]);

        assertFalse(result);
        assertEquals(
                List.of(
                        "disable",
                        "template:Password must contain at least one uppercase letter",
                        "add"),
                calls);
    }
}
