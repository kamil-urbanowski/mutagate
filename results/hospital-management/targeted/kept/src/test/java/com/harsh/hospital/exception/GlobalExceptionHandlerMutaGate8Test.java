package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate8Test {

    @Test
    void handleNotFoundReturnsProblemDetailWithNotFoundStatusTitleAndMessage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleNotFound(new NotFoundException("Patient 42 missing"));

        assertNotNull(result);
        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatus());
        assertEquals("Not Found", result.getTitle());
        assertEquals("Patient 42 missing", result.getDetail());
    }
}
