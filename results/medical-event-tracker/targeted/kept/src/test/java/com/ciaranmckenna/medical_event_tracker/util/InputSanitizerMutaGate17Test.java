package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate17Test {

    @Test
    void sanitizeTextHandlesNullBlankAndNormalInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertNull(sanitizer.sanitizeText(null));
        assertEquals("   ", sanitizer.sanitizeText("   "));
        assertEquals("", sanitizer.sanitizeText(""));
        assertEquals("hi there", sanitizer.sanitizeText("<b>hi</b>   there"));
    }
}
