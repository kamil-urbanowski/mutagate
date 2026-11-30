package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate6Test {

    @Test
    void handleDataIntegrityReturnsConflictProblemDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail detail = handler.handleDataIntegrity(
                new DataIntegrityViolationException("duplicate key"));

        assertNotNull(detail);
        assertEquals(HttpStatus.CONFLICT.value(), detail.getStatus());
        assertEquals("Conflict", detail.getTitle());
        assertEquals("The operation violates a uniqueness or integrity constraint.", detail.getDetail());
    }
}
