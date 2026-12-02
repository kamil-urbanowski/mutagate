package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class InputSanitizerMutaGate9Test {

    @Test
    void isSafeInputReturnsFalseForOnclickHandlerOnly() {
        InputSanitizer sanitizer = new InputSanitizer();

        // Contains only an onclick handler, so no earlier pattern matches
        assertFalse(sanitizer.isSafeInput("onclick=doSomething()"));
    }
}
