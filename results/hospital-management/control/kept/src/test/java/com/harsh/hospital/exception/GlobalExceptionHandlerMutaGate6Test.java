package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate6Test {

    @Test
    void handleForbiddenReturnsForbiddenProblemDetailWithExceptionMessage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleForbidden(
                new ForbiddenException("Doctors may only view their own appointments."));

        assertEquals(HttpStatus.FORBIDDEN.value(), result.getStatus());
        assertEquals("Forbidden", result.getTitle());
        assertEquals("Doctors may only view their own appointments.", result.getDetail());
        assertNull(result.getProperties());
    }
}
