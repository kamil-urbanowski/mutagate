package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class InputSanitizerMutaGate3Test {

    @Test
    void sanitizeMedicalDataRemovesQuotesBracketsAndEntitiesWithoutRecollapsingWhitespace() {
        InputSanitizer sanitizer = new InputSanitizer();

        // null passes through
        assertNull(sanitizer.sanitizeMedicalData(null));

        // whitespace-only input is returned untouched (sanitizeText returns it as-is)
        assertEquals("   ", sanitizer.sanitizeMedicalData("   "));
        assertEquals("", sanitizer.sanitizeMedicalData(""));

        // quotes removed, entity removed, leaving a double space that is not collapsed again
        assertEquals("Patient said Im fine  ok",
                sanitizer.sanitizeMedicalData("Patient said \"I'm fine\" &amp; ok"));

        // numeric entity removed
        assertEquals("doses", sanitizer.sanitizeMedicalData("dose&#39;s"));

        // lone '>' (no matching '<') survives sanitizeText but is stripped here
        assertEquals("5  3", sanitizer.sanitizeMedicalData("5 > 3"));

        // ampersand without terminating semicolon is not an entity and is kept
        assertEquals("A & B", sanitizer.sanitizeMedicalData("A & B"));
    }
}
