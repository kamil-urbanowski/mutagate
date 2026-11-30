package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class NotFoundExceptionMutaGate1Test {

    @Test
    void ofBuildsExceptionWithFormattedMessage() {
        NotFoundException ex = NotFoundException.of("Patient", 42);

        assertNotNull(ex);
        assertEquals("Patient not found: 42", ex.getMessage());
    }
}
