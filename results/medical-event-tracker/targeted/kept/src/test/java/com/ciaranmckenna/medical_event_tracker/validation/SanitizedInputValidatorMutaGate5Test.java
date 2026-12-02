package com.ciaranmckenna.medical_event_tracker.validation;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SanitizedInputValidatorMutaGate5Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public boolean isSafeInput(String input) {
            return true;
        }

        @Override
        public String sanitizeText(String input) {
            return "TEXT-TEXT-TEXT-TEXT-TEXT-TEXT-TEXT-TEXT";
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            return "med";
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
                SanitizedInputValidatorMutaGate5Test.class.getClassLoader(),
                new Class<?>[]{ConstraintValidatorContext.ConstraintViolationBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("addConstraintViolation")) {
                        return holder[0];
                    }
                    return null;
                });
        holder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                SanitizedInputValidatorMutaGate5Test.class.getClassLoader(),
                new Class<?>[]{ConstraintValidatorContext.class},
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
    void chooseSanitizerDependingOnAllowHtml() throws Exception {
        // allowHtml=false -> sanitizeMedicalData ("med", short) -> valid
        assertTrue(validator(false, 10).isValid("some input", context()));

        // allowHtml=true -> sanitizeText (long) -> too long -> invalid
        assertFalse(validator(true, 10).isValid("some input", context()));
    }
}
