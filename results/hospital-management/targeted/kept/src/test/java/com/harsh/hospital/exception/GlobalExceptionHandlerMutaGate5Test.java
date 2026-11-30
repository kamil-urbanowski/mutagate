package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate5Test {

    @Test
    void handleConflictReturnsConflictProblemDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleConflict(new ConflictException("slot already taken"));

        assertNotNull(result);
        assertEquals(HttpStatus.CONFLICT.value(), result.getStatus());
        assertEquals("Conflict", result.getTitle());
        assertEquals("slot already taken", result.getDetail());
    }
}
