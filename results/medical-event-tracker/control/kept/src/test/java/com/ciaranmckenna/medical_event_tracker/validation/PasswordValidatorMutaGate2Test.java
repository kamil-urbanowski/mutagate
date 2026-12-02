package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate2Test {

    @Test
    void initializeDoesNotAffectValidationBehaviour() {
        PasswordValidator validator = new PasswordValidator();

        final ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                (ConstraintValidatorContext.ConstraintViolationBuilder) Proxy.newProxyInstance(
                        ConstraintValidatorContext.ConstraintViolationBuilder.class.getClassLoader(),
                        new Class<?>[] {ConstraintValidatorContext.ConstraintViolationBuilder.class},
                        (p, m, a) -> {
                            if (m.getName().equals("addConstraintViolation")) {
                                return contextHolder[0];
                            }
                            if (m.getReturnType() == boolean.class) {
                                return false;
                            }
                            return null;
                        });

        contextHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                ConstraintValidatorContext.class.getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                (p, m, a) -> {
                    if (m.getName().equals("buildConstraintViolationWithTemplate")) {
                        return builder;
                    }
                    if (m.getReturnType() == boolean.class) {
                        return false;
                    }
                    return null;
                });

        ConstraintValidatorContext context = contextHolder[0];

        // Passing null must be tolerated: initialize does nothing with the annotation
        assertDoesNotThrow(() -> validator.initialize(null));

        assertTrue(validator.isValid("Abcdef1!", context));
        assertFalse(validator.isValid("abcdef1!", context));
        assertFalse(validator.isValid(null, context));

        // Calling initialize again must not change behaviour
        assertDoesNotThrow(() -> validator.initialize(null));
        assertTrue(validator.isValid("Abcdef1!", context));
        assertFalse(validator.isValid("Abcdefg1", context));
    }
}
