package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InputSanitizerMutaGate4Test {

    @Test
    void sanitizePatientNotesSanitizesThenTruncates() {
        InputSanitizer sanitizer = new InputSanitizer();

        // null passes through
        assertNull(sanitizer.sanitizePatientNotes(null, 10));

        // empty string passes through
        assertEquals("", sanitizer.sanitizePatientNotes("", 10));

        // length exactly equal to maxLength is not truncated
        assertEquals("Hello world", sanitizer.sanitizePatientNotes("Hello world", 11));

        // length one over maxLength is truncated to maxLength with ellipsis
        String truncated = sanitizer.sanitizePatientNotes("abcdefghijkl", 11);
        assertEquals("abcdefgh...", truncated);
        assertEquals(11, truncated.length());

        // medical-data sanitization: tags, quotes, and entities are removed
        assertEquals("Pain severe its  bad",
                sanitizer.sanitizePatientNotes("<b>Pain</b> \"severe\" it's &amp; bad", 100));

        // script content is removed
        assertEquals("Take rest",
                sanitizer.sanitizePatientNotes("Take <script>alert(1)</script>rest", 100));

        // truncation applies to the sanitized text, not the raw input
        assertEquals("abcde...",
                sanitizer.sanitizePatientNotes("<b>abcdefghij</b>", 8));

        // sanitized text that fits is not truncated even if raw input is longer than max
        assertEquals("abcde",
                sanitizer.sanitizePatientNotes("<b>abcde</b>", 5));
    }
}
