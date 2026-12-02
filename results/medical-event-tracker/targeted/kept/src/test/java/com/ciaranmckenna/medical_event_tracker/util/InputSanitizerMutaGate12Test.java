package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InputSanitizerMutaGate12Test {

    @Test
    void truncatesLongNotesToMaxLengthWithEllipsis() {
        InputSanitizer sanitizer = new InputSanitizer();

        String result = sanitizer.sanitizePatientNotes("abcdefghij", 8);

        assertEquals("abcde...", result);
        assertEquals(8, result.length());
    }
}
