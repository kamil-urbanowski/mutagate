package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InputSanitizerMutaGate16Test {

    @Test
    void sanitizePatientNotesReturnsSanitizedAndTruncatedText() {
        InputSanitizer sanitizer = new InputSanitizer();

        // Not truncated: returns the sanitized text, not an empty string
        assertEquals("Patient has a mild headache",
                sanitizer.sanitizePatientNotes("Patient has <b>a mild</b> headache", 100));

        // Truncated: first (maxLength - 3) chars followed by "..."
        assertEquals("Patient...",
                sanitizer.sanitizePatientNotes("Patient has a mild headache", 10));
    }
}
