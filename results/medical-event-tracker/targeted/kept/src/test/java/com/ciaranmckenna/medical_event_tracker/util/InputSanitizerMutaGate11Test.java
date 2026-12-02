package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate11Test {

    @Test
    void notesExactlyAtMaxLengthAreNotTruncated() {
        InputSanitizer sanitizer = new InputSanitizer();

        String result = sanitizer.sanitizePatientNotes("abcdefghij", 10);

        assertEquals("abcdefghij", result);
    }
}
