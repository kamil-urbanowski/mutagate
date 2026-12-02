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

class SanitizedInputValidatorMutaGate10Test {

    @Test
    void returnsFalseWhenSanitizedInputExceedsMaxLength() throws Exception {
        InputSanitizer sanitizer = new InputSanitizer() {
            @Override
            public boolean isSafeInput(String input) {
                return true;
            }

            @Override
            public String sanitizeMedicalData(String medicalText) {
                return "this-is-way-too-long";
            }

            @Override
            public String sanitizeText(String input) {
                return "this-is-way-too-long";
            }
        };

        SanitizedInputValidator validator = new SanitizedInputValidator();
        Field field = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        field.setAccessible(true);
        field.set(validator, sanitizer);

        validator.initialize(new SanitizedInput() {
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
        });

        final ConstraintValidatorContext[] ctxHolder = new ConstraintValidatorContext[1];
        final ConstraintValidatorContext.ConstraintViolationBuilder builder =
            (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                (proxy, method, args) -> {
                    if (method.getReturnType() == ConstraintValidatorContext.class) {
                        return ctxHolder[0];
                    }
                    return null;
                });
        ctxHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[] {ConstraintValidatorContext.class},
            (proxy, method, args) -> {
                if (method.getReturnType() == ConstraintValidatorContext.ConstraintViolationBuilder.class) {
                    return builder;
                }
                return null;
            });

        boolean result = validator.isValid("some input", ctxHolder[0]);

        assertFalse(result);
        assertTrue(validator.isValid("   ", ctxHolder[0]));
    }
}
