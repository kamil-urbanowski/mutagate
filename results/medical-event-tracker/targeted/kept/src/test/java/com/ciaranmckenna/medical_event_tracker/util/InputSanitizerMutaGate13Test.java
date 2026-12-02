package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InputSanitizerMutaGate13Test {

    @Test
    void sanitizePatientNotesHandlesNullAndNonNullInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertNull(sanitizer.sanitizePatientNotes(null, 10));
        assertEquals("hello", sanitizer.sanitizePatientNotes("hello", 10));
    }
}
