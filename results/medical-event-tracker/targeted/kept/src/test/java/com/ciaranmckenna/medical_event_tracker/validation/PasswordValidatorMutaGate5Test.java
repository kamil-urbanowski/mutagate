package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate5Test {

    @Test
    void missingLowercaseRecordsViolationWithMessage() {
        List<String> templates = new ArrayList<>();
        List<String> added = new ArrayList<>();
        List<String> disabled = new ArrayList<>();

        ClassLoader loader = getClass().getClassLoader();

        Object[] contextHolder = new Object[1];

        Object builder = Proxy.newProxyInstance(
                loader,
                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("addConstraintViolation")) {
                        added.add("added");
                        return contextHolder[0];
                    }
                    return null;
                });

        Object context = Proxy.newProxyInstance(
                loader,
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "disableDefaultConstraintViolation":
                            disabled.add("disabled");
                            return null;
                        case "buildConstraintViolationWithTemplate":
                            templates.add((String) args[0]);
                            return builder;
                        default:
                            return null;
                    }
                });
        contextHolder[0] = context;

        PasswordValidator validator = new PasswordValidator();
        boolean result = validator.isValid("ABCDEFG1!", (ConstraintValidatorContext) context);

        assertFalse(result);
        assertEquals(List.of("Password must contain at least one lowercase letter"), templates);
        assertEquals(1, disabled.size());
        assertEquals(1, added.size());
    }
}
