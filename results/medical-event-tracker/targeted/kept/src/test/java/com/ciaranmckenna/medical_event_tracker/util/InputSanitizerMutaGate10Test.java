package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class InputSanitizerMutaGate10Test {

    @Test
    void sanitizeMedicalDataReturnsNullForNullInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        assertNull(sanitizer.sanitizeMedicalData(null));
    }
}
