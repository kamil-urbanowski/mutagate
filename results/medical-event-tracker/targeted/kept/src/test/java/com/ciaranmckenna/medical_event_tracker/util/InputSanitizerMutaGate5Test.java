package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate5Test {

    @Test
    void isSafeInputReturnsFalseForJavascriptProtocolWithoutOtherDangerousPatterns() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertFalse(sanitizer.isSafeInput("javascript:alert(1)"));
    }
}
