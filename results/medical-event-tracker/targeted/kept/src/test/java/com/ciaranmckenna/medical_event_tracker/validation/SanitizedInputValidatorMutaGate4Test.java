package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class SanitizedInputValidatorMutaGate4Test {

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

    private static SanitizedInput annotation(boolean allowHtml, int maxLength) {
        return new SanitizedInput() {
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
                return allowHtml;
            }

            @Override
            public int maxLength() {
                return maxLength;
            }

            @Override
            public Class<? extends Annotation> annotationType() {
                return SanitizedInput.class;
            }
        };
    }

    private static ConstraintValidatorContext context() {
        final ConstraintValidatorContext[] holder = new ConstraintValidatorContext[1];
        Object builder = Proxy.newProxyInstance(
                ConstraintValidatorContext.class.getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("addConstraintViolation")) {
                        return holder[0];
                    }
                    return null;
                });
        holder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                ConstraintValidatorContext.class.getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                        return builder;
                    }
                    return null;
                });
        return holder[0];
    }

    private static SanitizedInputValidator validator(boolean allowHtml, int maxLength) throws Exception {
        SanitizedInputValidator v = new SanitizedInputValidator();
        Field f = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        f.setAccessible(true);
        f.set(v, new StubSanitizer());
        v.initialize(annotation(allowHtml, maxLength));
        return v;
    }

    @Test
    void lengthCheckAppliesOnlyWhenMaxLengthIsPositive() throws Exception {
        String longValue = "abcdefghij";

        // maxLength positive: too-long input must be rejected
        assertFalse(validator(false, 5).isValid(longValue, context()));
        assertFalse(validator(true, 5).isValid(longValue, context()));

        // maxLength positive and input within limit: valid
        assertTrue(validator(false, 20).isValid(longValue, context()));

        // maxLength not positive (default -1 or 0): no length check
        assertTrue(validator(false, -1).isValid(longValue, context()));
        assertTrue(validator(false, 0).isValid(longValue, context()));
    }
}
