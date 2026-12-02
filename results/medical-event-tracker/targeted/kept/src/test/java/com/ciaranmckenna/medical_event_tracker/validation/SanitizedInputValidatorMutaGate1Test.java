package com.ciaranmckenna.medical_event_tracker.validation;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.Payload;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SanitizedInputValidatorMutaGate1Test {

    private static class StubSanitizer extends InputSanitizer {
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

    private static class StubAnnotation implements SanitizedInput {
        private final boolean allowHtml;
        private final int maxLength;

        StubAnnotation(boolean allowHtml, int maxLength) {
            this.allowHtml = allowHtml;
            this.maxLength = maxLength;
        }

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
    }

    @Test
    void maxLengthZeroDisablesLengthCheck() throws Exception {
        SanitizedInputValidator validator = new SanitizedInputValidator();
        Field field = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        field.setAccessible(true);
        field.set(validator, new StubSanitizer());

        validator.initialize(new StubAnnotation(false, 0));

        // With maxLength == 0 the length check must be skipped, so non-empty input is valid.
        assertTrue(validator.isValid("some medical text", null));
    }
}
