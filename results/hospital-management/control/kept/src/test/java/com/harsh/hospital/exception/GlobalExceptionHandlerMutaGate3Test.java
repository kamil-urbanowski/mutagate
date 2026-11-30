package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate3Test {

    @Test
    void handleNotFoundBuildsProblemDetailWithStatusTitleAndMessage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        NotFoundException ex = new NotFoundException("Patient 42 was not found");

        ProblemDetail result = handler.handleNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatus());
        assertEquals("Not Found", result.getTitle());
        assertEquals("Patient 42 was not found", result.getDetail());
        assertNull(result.getProperties());
    }
}
