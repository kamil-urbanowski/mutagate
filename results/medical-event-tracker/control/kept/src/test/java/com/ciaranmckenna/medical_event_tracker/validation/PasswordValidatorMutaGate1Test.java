package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PasswordValidatorMutaGate1Test {

    private static class Recorder {
        final List<String> messages = new ArrayList<>();
        int disableCalls = 0;
        String pending;
        ConstraintValidatorContext context;
        Object builder;

        Recorder() {
            Class<?> builderType = ConstraintValidatorContext.ConstraintViolationBuilder.class;
            InvocationHandler builderHandler = (proxy, method, args) -> {
                if (method.getName().equals("addConstraintViolation")) {
                    messages.add(pending);
                    return context;
                }
                return defaultFor(method, proxy);
            };
            builder = Proxy.newProxyInstance(
                    getClass().getClassLoader(), new Class<?>[] {builderType}, builderHandler);

            InvocationHandler contextHandler = (proxy, method, args) -> {
                switch (method.getName()) {
                    case "disableDefaultConstraintViolation":
                        disableCalls++;
                        return null;
                    case "buildConstraintViolationWithTemplate":
                        pending = (String) args[0];
                        return builder;
                    default:
                        return defaultFor(method, proxy);
                }
            };
            context = (ConstraintValidatorContext) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[] {ConstraintValidatorContext.class},
                    contextHandler);
        }

        private static Object defaultFor(Method method, Object proxy) {
            switch (method.getName()) {
                case "toString":
                    return "recorder-proxy";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return false;
                default:
                    return null;
            }
        }
    }

    private void assertRejected(String password, String expectedMessage) {
        PasswordValidator validator = new PasswordValidator();
        Recorder recorder = new Recorder();
        assertFalse(validator.isValid(password, recorder.context), "should be invalid: " + password);
        assertEquals(1, recorder.disableCalls, "default violation disabled once: " + password);
        assertEquals(List.of(expectedMessage), recorder.messages, "message for: " + password);
    }

    @Test
    void validatesPasswordRulesAndReportsSpecificMessages() {
        PasswordValidator validator = new PasswordValidator();

        // null and blank: rejected without any custom violation
        Recorder nullRecorder = new Recorder();
        assertFalse(validator.isValid(null, nullRecorder.context));
        assertTrue(nullRecorder.messages.isEmpty());
        assertEquals(0, nullRecorder.disableCalls);

        Recorder blankRecorder = new Recorder();
        assertFalse(validator.isValid("        ", blankRecorder.context));
        assertTrue(blankRecorder.messages.isEmpty());
        assertEquals(0, blankRecorder.disableCalls);

        // each rule failure reports its own message
        assertRejected("Ab1!xyz", "Password must be at least 8 characters long");
        assertRejected("abcdef1!", "Password must contain at least one uppercase letter");
        assertRejected("ABCDEF1!", "Password must contain at least one lowercase letter");
        assertRejected("Abcdefg!", "Password must contain at least one digit");
        assertRejected("Abcdefg1", "Password must contain at least one special character");

        // order of checks: multiple failures report the first failing rule
        assertRejected("abc", "Password must be at least 8 characters long");
        assertRejected("abcdefgh", "Password must contain at least one uppercase letter");
        assertRejected("ABCDEFGH", "Password must contain at least one lowercase letter");
        assertRejected("Abcdefgh", "Password must contain at least one digit");

        // valid passwords (exactly minimum length, and longer) add no violations
        Recorder validRecorder = new Recorder();
        assertTrue(validator.isValid("Abcdef1!", validRecorder.context));
        assertTrue(validator.isValid("Str0ng_Passw0rd?Yes", validRecorder.context));
        assertTrue(validRecorder.messages.isEmpty());
        assertEquals(0, validRecorder.disableCalls);
    }
}
