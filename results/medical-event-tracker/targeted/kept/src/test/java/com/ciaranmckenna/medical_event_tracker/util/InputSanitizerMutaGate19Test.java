package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class InputSanitizerMutaGate19Test {

    @Test
    void sanitizeTextReturnsOriginalInputForNullAndBlankValues() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertNull(sanitizer.sanitizeText(null));

        String blank = "   ";
        assertSame(blank, sanitizer.sanitizeText(blank));

        String empty = "";
        assertSame(empty, sanitizer.sanitizeText(empty));
    }
}
