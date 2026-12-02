package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SanitizedInputValidatorMutaGate1Test {

    static class FakeSanitizer extends InputSanitizer {
        boolean safe = true;
        String textResult = "";
        String medicalResult = "";
        int safeCalls = 0;
        int textCalls = 0;
        int medicalCalls = 0;

        @Override
        public boolean isSafeInput(String input) {
            safeCalls++;
            return safe;
        }

        @Override
        public String sanitizeText(String input) {
            textCalls++;
            return textResult;
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            medicalCalls++;
            return medicalResult;
        }
    }

    static class Recorder {
        final List<String> messages = new ArrayList<>();
        int disableCalls = 0;
    }

    private static ConstraintValidatorContext context(Recorder rec) {
        ClassLoader cl = SanitizedInputValidatorMutaGate1Test.class.getClassLoader();
        ConstraintValidatorContext[] holder = new ConstraintValidatorContext[1];
        holder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
            cl, new Class<?>[] {ConstraintValidatorContext.class}, (proxy, method, args) -> {
                if (method.getName().equals("disableDefaultConstraintViolation")) {
                    rec.disableCalls++;
                    return null;
                }
                if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                    rec.messages.add((String) args[0]);
                    Class<?> builderType = method.getReturnType();
                    return Proxy.newProxyInstance(cl, new Class<?>[] {builderType}, (p2, m2, a2) -> {
                        if (m2.getName().equals("addConstraintViolation")) {
                            return holder[0];
                        }
                        return null;
                    });
                }
                if (method.getName().equals("toString")) {
                    return "ctx";
                }
                if (method.getName().equals("hashCode")) {
                    return 1;
                }
                if (method.getName().equals("equals")) {
                    return proxy == args[0];
                }
                return null;
            });
        return holder[0];
    }

    private static SanitizedInput annotation(boolean html, int max) {
        return new SanitizedInput() {
            @Override
            public String message() {
                return "m";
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
                return html;
            }

            @Override
            public int maxLength() {
                return max;
            }

            @Override
            public Class<? extends Annotation> annotationType() {
                return SanitizedInput.class;
            }
        };
    }

    private static SanitizedInputValidator validator(FakeSanitizer s, boolean html, int max) throws Exception {
        SanitizedInputValidator v = new SanitizedInputValidator();
        Field f = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        f.setAccessible(true);
        f.set(v, s);
        v.initialize(annotation(html, max));
        return v;
    }

    @Test
    void isValidHandlesSafetyAndLengthBranches() throws Exception {
        // null and blank: valid, sanitizer never consulted
        FakeSanitizer s0 = new FakeSanitizer();
        Recorder r0 = new Recorder();
        SanitizedInputValidator v0 = validator(s0, false, 5);
        assertTrue(v0.isValid(null, context(r0)));
        assertTrue(v0.isValid("   ", context(r0)));
        assertTrue(v0.isValid("", context(r0)));
        assertEquals(0, s0.safeCalls);
        assertTrue(r0.messages.isEmpty());

        // unsafe input: invalid, dangerous message, no sanitization
        FakeSanitizer s1 = new FakeSanitizer();
        s1.safe = false;
        Recorder r1 = new Recorder();
        SanitizedInputValidator v1 = validator(s1, false, 5);
        assertFalse(v1.isValid("bad", context(r1)));
        assertEquals(1, r1.disableCalls);
        assertEquals(List.of(
            "Input contains potentially dangerous content that could pose security risks"), r1.messages);
        assertEquals(0, s1.medicalCalls);
        assertEquals(0, s1.textCalls);

        // allowHtml=false uses medical sanitizer; too long
        FakeSanitizer s2 = new FakeSanitizer();
        s2.medicalResult = "123456";
        s2.textResult = "1";
        Recorder r2 = new Recorder();
        SanitizedInputValidator v2 = validator(s2, false, 5);
        assertFalse(v2.isValid("abc", context(r2)));
        assertEquals(1, s2.medicalCalls);
        assertEquals(0, s2.textCalls);
        assertEquals(1, r2.disableCalls);
        assertEquals(List.of("Input is too long after sanitization (max 5 characters)"), r2.messages);

        // allowHtml=true uses text sanitizer; too long
        FakeSanitizer s3 = new FakeSanitizer();
        s3.textResult = "123456";
        s3.medicalResult = "1";
        Recorder r3 = new Recorder();
        SanitizedInputValidator v3 = validator(s3, true, 5);
        assertFalse(v3.isValid("abc", context(r3)));
        assertEquals(1, s3.textCalls);
        assertEquals(0, s3.medicalCalls);
        assertEquals(List.of("Input is too long after sanitization (max 5 characters)"), r3.messages);

        // exactly at the limit: valid
        FakeSanitizer s4 = new FakeSanitizer();
        s4.medicalResult = "12345";
        Recorder r4 = new Recorder();
        SanitizedInputValidator v4 = validator(s4, false, 5);
        assertTrue(v4.isValid("abcdefghij", context(r4)));
        assertTrue(r4.messages.isEmpty());
        assertEquals(0, r4.disableCalls);

        // maxLength not positive: length check skipped entirely
        FakeSanitizer s5 = new FakeSanitizer();
        s5.medicalResult = "this is very long indeed";
        s5.textResult = "this is very long indeed";
        Recorder r5 = new Recorder();
        SanitizedInputValidator v5 = validator(s5, false, -1);
        assertTrue(v5.isValid("abc", context(r5)));
        SanitizedInputValidator v6 = validator(s5, true, 0);
        assertTrue(v6.isValid("abc", context(r5)));
        assertEquals(0, s5.medicalCalls);
        assertEquals(0, s5.textCalls);
        assertTrue(r5.messages.isEmpty());
    }
}
