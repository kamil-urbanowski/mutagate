package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class InputSanitizerMutaGate6Test {

    @Test
    void isSafeInputReturnsFalseForVbscriptProtocolOnly() {
        InputSanitizer sanitizer = new InputSanitizer();

        // Contains only the vbscript: pattern, so no earlier check returns false
        // and no later pattern matches.
        assertFalse(sanitizer.isSafeInput("vbscript:msgbox(1)"));
    }
}
