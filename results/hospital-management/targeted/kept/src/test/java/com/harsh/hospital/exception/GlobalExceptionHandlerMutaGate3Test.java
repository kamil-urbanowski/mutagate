package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;

class GlobalExceptionHandlerMutaGate3Test {

    @Test
    void handleBadCredentialsReturnsUnauthorizedProblemDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleBadCredentials(new BadCredentialsException("secret internal"));

        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED.value(), result.getStatus());
        assertEquals("Unauthorized", result.getTitle());
        assertEquals("Invalid username or password.", result.getDetail());
    }
}
