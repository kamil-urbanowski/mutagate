package com.ciaranmckenna.medical_event_tracker.validation;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SanitizedInputValidatorMutaGate3Test {

    private static class UnsafeSanitizer extends InputSanitizer {
        @Override
        public boolean isSafeInput(String input) {
            return false;
        }
    }

    private static ConstraintValidatorContext newContext() {
        final ConstraintValidatorContext[] holder = new ConstraintValidatorContext[1];
        InvocationHandler builderHandler = (proxy, method, args) -> {
            if (method.getReturnType().isAssignableFrom(ConstraintValidatorContext.class)
                    && method.getReturnType() != Object.class) {
                return holder[0];
            }
            return null;
        };
        InvocationHandler contextHandler = (proxy, method, args) -> {
            if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                return Proxy.newProxyInstance(
                        SanitizedInputValidatorMutaGate3Test.class.getClassLoader(),
                        new Class<?>[]{method.getReturnType()},
                        builderHandler);
            }
            return null;
        };
        holder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                SanitizedInputValidatorMutaGate3Test.class.getClassLoader(),
                new Class<?>[]{ConstraintValidatorContext.class},
                contextHandler);
        return holder[0];
    }

    @Test
    void nullAndBlankAreValidWhileNonBlankIsCheckedForSafety() throws Exception {
        SanitizedInputValidator validator = new SanitizedInputValidator();
        Field field = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        field.setAccessible(true);
        field.set(validator, new UnsafeSanitizer());

        ConstraintValidatorContext context = newContext();

        assertTrue(validator.isValid(null, context));
        assertTrue(validator.isValid("", context));
        assertTrue(validator.isValid("   ", context));
        assertFalse(validator.isValid("some unsafe text", context));
    }
}
