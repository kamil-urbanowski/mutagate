package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class InputSanitizerMutaGate4Test {

    @Test
    void isSafeInputReturnsFalseForScriptTag() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertFalse(sanitizer.isSafeInput("<script>alert('x')</script>"));
    }
}
