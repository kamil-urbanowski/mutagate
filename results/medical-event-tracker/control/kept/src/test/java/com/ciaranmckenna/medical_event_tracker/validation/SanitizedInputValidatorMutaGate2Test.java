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

class SanitizedInputValidatorMutaGate2Test {

    private static class FakeSanitizer extends InputSanitizer {
        @Override
        public boolean isSafeInput(String input) {
            return true;
        }

        @Override
        public String sanitizeText(String input) {
            return "12345678"; // length 8
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            return "12"; // length 2
        }
    }

    private static class FakeAnnotation implements SanitizedInput {
        private final boolean allowHtml;
        private final int maxLength;

        FakeAnnotation(boolean allowHtml, int maxLength) {
            this.allowHtml = allowHtml;
            this.maxLength = maxLength;
        }

        @Override
        public String message() {
            return "m";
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

    private static ConstraintValidatorContext context() {
        ClassLoader cl = SanitizedInputValidatorMutaGate2Test.class.getClassLoader();
        Class<?> builderType = ConstraintValidatorContext.ConstraintViolationBuilder.class;
        Object builder = Proxy.newProxyInstance(cl, new Class<?>[] {builderType}, (p, m, a) -> null);
        return (ConstraintValidatorContext) Proxy.newProxyInstance(
                cl,
                new Class<?>[] {ConstraintValidatorContext.class},
                (p, m, a) -> m.getName().equals("buildConstraintViolationWithTemplate") ? builder : null);
    }

    private static SanitizedInputValidator validator(boolean allowHtml, int maxLength) throws Exception {
        SanitizedInputValidator v = new SanitizedInputValidator();
        Field f = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        f.setAccessible(true);
        f.set(v, new FakeSanitizer());
        v.initialize(new FakeAnnotation(allowHtml, maxLength));
        return v;
    }

    @Test
    void initializeStoresAllowHtmlAndMaxLengthFromAnnotation() throws Exception {
        ConstraintValidatorContext ctx = context();
        String input = "some input";

        // allowHtml=true uses sanitizeText (length 8)
        assertFalse(validator(true, 5).isValid(input, ctx));
        assertTrue(validator(true, 8).isValid(input, ctx));

        // allowHtml=false uses sanitizeMedicalData (length 2)
        assertTrue(validator(false, 5).isValid(input, ctx));
        assertFalse(validator(false, 1).isValid(input, ctx));
        assertTrue(validator(false, 2).isValid(input, ctx));

        // non-positive maxLength disables the length check
        assertTrue(validator(true, -1).isValid(input, ctx));
        assertTrue(validator(true, 0).isValid(input, ctx));
    }
}
