package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate3Test {

    @Test
    void tooShortPasswordRecordsLengthViolation() {
        List<String> calls = new ArrayList<>();
        List<String> templates = new ArrayList<>();

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (proxy, method, args) -> {
                            calls.add("builder." + method.getName());
                            return null;
                        });

        ConstraintValidatorContext context =
                (ConstraintValidatorContext) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.class},
                        (proxy, method, args) -> {
                            calls.add("context." + method.getName());
                            if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                                templates.add((String) args[0]);
                                return builder;
                            }
                            return null;
                        });

        PasswordValidator validator = new PasswordValidator();
        boolean result = validator.isValid("Ab1!", context);

        assertFalse(result);
        assertEquals(List.of("Password must be at least 8 characters long"), templates);
        assertEquals(
                List.of(
                        "context.disableDefaultConstraintViolation",
                        "context.buildConstraintViolationWithTemplate",
                        "builder.addConstraintViolation"),
                calls);
    }
}
