package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class InputSanitizerMutaGate15Test {

    @Test
    void sanitizePatientNotesReturnsNullForNullInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertNull(sanitizer.sanitizePatientNotes(null, 10));
    }
}
