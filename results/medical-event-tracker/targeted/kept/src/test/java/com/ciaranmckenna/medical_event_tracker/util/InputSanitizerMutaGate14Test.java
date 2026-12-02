package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate14Test {

    @Test
    void sanitizePatientNotesTruncatesOnlyWhenTooLong() {
        InputSanitizer sanitizer = new InputSanitizer();

        // Longer than max: truncated to maxLength - 3 chars plus "..."
        assertEquals("abcde...", sanitizer.sanitizePatientNotes("abcdefghij", 8));

        // Shorter than max: returned unchanged
        assertEquals("abc", sanitizer.sanitizePatientNotes("abc", 10));

        // Exactly max length: returned unchanged
        assertEquals("abcdefgh", sanitizer.sanitizePatientNotes("abcdefgh", 8));
    }
}
