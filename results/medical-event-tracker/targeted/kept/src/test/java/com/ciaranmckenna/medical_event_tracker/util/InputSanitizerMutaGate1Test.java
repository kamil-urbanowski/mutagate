package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate1Test {

    @Test
    void isSafeInputHandlesEmptyAndDangerousInputCorrectly() {
        InputSanitizer sanitizer = new InputSanitizer();

        // Null, empty and blank input are treated as safe
        assertTrue(sanitizer.isSafeInput(null));
        assertTrue(sanitizer.isSafeInput(""));
        assertTrue(sanitizer.isSafeInput("   "));

        // Ordinary non-empty text is safe
        assertTrue(sanitizer.isSafeInput("Patient reports mild headache"));

        // Non-empty dangerous input must be rejected
        assertFalse(sanitizer.isSafeInput("<script>alert(1)</script>"));
        assertFalse(sanitizer.isSafeInput("javascript:alert(1)"));
        assertFalse(sanitizer.isSafeInput("vbscript:msgbox"));
        assertFalse(sanitizer.isSafeInput("<img onerror=alert(1)>"));
    }
}
