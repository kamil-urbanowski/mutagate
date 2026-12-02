package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SanitizedInputValidatorMutaGate7Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public boolean isSafeInput(String input) {
            return true;
        }

        @Override
        public String sanitizeText(String input) {
            return input;
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }
    }

    @Test
    void tooLongInputDisablesDefaultViolationAndAddsCustomOne() throws Exception {
        final List<String> calls = new ArrayList<>();
        final List<String> templates = new ArrayList<>();

        final ConstraintValidatorContext[] holder = new ConstraintValidatorContext[1];

        final Object builder = Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("addConstraintViolation")) {
                        calls.add("add");
                        return holder[0];
                    }
                    return null;
                });

        holder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "disableDefaultConstraintViolation":
                            calls.add("disable");
                            return null;
                        case "buildConstraintViolationWithTemplate":
                            calls.add("build");
                            templates.add((String) args[0]);
                            return builder;
                        default:
                            return null;
                    }
                });

        SanitizedInput annotation = new SanitizedInput() {
            @Override
            public String message() {
                return "msg";
            }

            @Override
            public Class<?>[] groups() {
                return new Class<?>[0];
            }

            @SuppressWarnings("unchecked")
            @Override
            public Class<? extends Payload>[] payload() {
                return (Class<? extends Payload>[]) new Class<?>[0];
            }

            @Override
            public boolean allowHtml() {
                return false;
            }

            @Override
            public int maxLength() {
                return 5;
            }

            @Override
            public Class<? extends Annotation> annotationType() {
                return SanitizedInput.class;
            }
        };

        SanitizedInputValidator validator = new SanitizedInputValidator();
        Field field = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        field.setAccessible(true);
        field.set(validator, new StubSanitizer());
        validator.initialize(annotation);

        boolean result = validator.isValid("abcdefghij", holder[0]);

        assertFalse(result);
        assertEquals(List.of("disable", "build", "add"), calls);
        assertEquals(1, templates.size());
        assertEquals("Input is too long after sanitization (max 5 characters)", templates.get(0));
    }
}
