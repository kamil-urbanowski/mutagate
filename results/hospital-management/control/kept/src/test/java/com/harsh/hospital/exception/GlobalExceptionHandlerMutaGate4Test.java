package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate4Test {

    @Test
    void handleConflictReturnsConflictProblemDetailWithMessage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleConflict(new ConflictException("Slot already booked"));

        assertEquals(HttpStatus.CONFLICT.value(), result.getStatus());
        assertEquals("Conflict", result.getTitle());
        assertEquals("Slot already booked", result.getDetail());
        assertNull(result.getProperties());
    }
}
