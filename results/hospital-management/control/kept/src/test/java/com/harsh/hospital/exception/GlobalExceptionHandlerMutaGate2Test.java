package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate2Test {

    @Test
    void handleDataIntegrityReturnsConflictProblemWithGenericDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        DataIntegrityViolationException ex =
                new DataIntegrityViolationException("duplicate key value violates constraint uk_slot");

        ProblemDetail result = handler.handleDataIntegrity(ex);

        assertEquals(HttpStatus.CONFLICT.value(), result.getStatus());
        assertEquals("Conflict", result.getTitle());
        assertEquals(
                "The operation violates a uniqueness or integrity constraint.",
                result.getDetail());
        assertNull(result.getProperties());
    }
}
