package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate7Test {

    @Test
    void isSafeInputRejectsOnloadHandlerOnly() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertFalse(sanitizer.isSafeInput("onload=doSomething()"));
        assertFalse(sanitizer.isSafeInput("<body ONLOAD = x>"));
        assertTrue(sanitizer.isSafeInput("Patient reported mild headache"));
    }
}
