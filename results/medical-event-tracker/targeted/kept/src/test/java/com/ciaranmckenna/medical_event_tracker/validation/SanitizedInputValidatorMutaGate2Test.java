package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class SanitizedInputValidatorMutaGate2Test {

    private static class FixedSanitizer extends InputSanitizer {
        @Override
        public boolean isSafeInput(String input) {
            return true;
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }

        @Override
        public String sanitizeText(String input) {
            return input;
        }
    }

    private static class FixedAnnotation implements SanitizedInput {
        private final int max;

        FixedAnnotation(int max) {
            this.max = max;
        }

        @Override
        public String message() {
            return "msg";
        }

        @Override
        public Class<?>[] groups() {
            return new Class<?>[0];
        }

        @Override
        @SuppressWarnings("unchecked")
        public Class<? extends Payload>[] payload() {
            return (Class<? extends Payload>[]) new Class<?>[0];
        }

        @Override
        public boolean allowHtml() {
            return false;
        }

        @Override
        public int maxLength() {
            return max;
        }

        @Override
        public Class<? extends Annotation> annotationType() {
            return SanitizedInput.class;
        }
    }

    @Test
    void inputExactlyAtMaxLengthIsValid() throws Exception {
        SanitizedInputValidator validator = new SanitizedInputValidator();
        Field field = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        field.setAccessible(true);
        field.set(validator, new FixedSanitizer());

        validator.initialize(new FixedAnnotation(5));

        ConstraintValidatorContext context = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                (proxy, method, args) -> null);

        // Sanitized length (5) equals maxLength (5): must be valid.
        assertTrue(validator.isValid("abcde", context));
    }
}
