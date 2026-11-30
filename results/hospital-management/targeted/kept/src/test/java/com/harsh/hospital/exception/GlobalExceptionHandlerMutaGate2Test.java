package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;

class GlobalExceptionHandlerMutaGate2Test {

    @Test
    void handleAccessDeniedReturnsForbiddenProblemDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleAccessDenied(new AccessDeniedException("secret reason"));

        assertNotNull(result);
        assertEquals(HttpStatus.FORBIDDEN.value(), result.getStatus());
        assertEquals("Forbidden", result.getTitle());
        assertEquals("Access is denied.", result.getDetail());
    }
}
