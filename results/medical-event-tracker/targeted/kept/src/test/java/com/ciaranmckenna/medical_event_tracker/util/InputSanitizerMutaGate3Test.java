package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class InputSanitizerMutaGate3Test {

    @Test
    void isSafeInputReturnsTrueForNullAndBlankInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertTrue(sanitizer.isSafeInput(null));
        assertTrue(sanitizer.isSafeInput(""));
        assertTrue(sanitizer.isSafeInput("   "));
    }
}
