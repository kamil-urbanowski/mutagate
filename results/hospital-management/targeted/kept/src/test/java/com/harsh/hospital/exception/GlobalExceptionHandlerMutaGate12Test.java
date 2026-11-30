package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate12Test {

    @Test
    void handleNotFoundReturnsProblemDetailWithStatusTitleAndDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleNotFound(new NotFoundException("missing thing"));

        assertNotNull(result);
        assertEquals(404, result.getStatus());
        assertEquals("Not Found", result.getTitle());
        assertEquals("missing thing", result.getDetail());
    }
}
