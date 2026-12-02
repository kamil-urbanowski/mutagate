package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputSanitizerMutaGate2Test {

    @Test
    void isSafeInputHandlesNullBlankAndDangerousInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        // Null and blank inputs are treated as safe (the mutant would throw an NPE on null)
        assertTrue(sanitizer.isSafeInput(null));
        assertTrue(sanitizer.isSafeInput(""));
        assertTrue(sanitizer.isSafeInput("   "));

        // Dangerous input must be rejected (the mutant would return true early)
        assertFalse(sanitizer.isSafeInput("<script>alert('x')</script>"));
        assertFalse(sanitizer.isSafeInput("javascript:alert(1)"));
        assertFalse(sanitizer.isSafeInput("<img onerror=alert(1)>"));

        // Ordinary text is safe
        assertTrue(sanitizer.isSafeInput("Patient reports mild headache"));
    }
}
