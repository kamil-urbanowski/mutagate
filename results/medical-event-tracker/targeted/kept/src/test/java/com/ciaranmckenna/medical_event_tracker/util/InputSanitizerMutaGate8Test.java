package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class InputSanitizerMutaGate8Test {

    @Test
    void isSafeInputReturnsFalseForOnErrorHandlerOnly() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertFalse(sanitizer.isSafeInput("onerror=alert(1)"));
    }
}
