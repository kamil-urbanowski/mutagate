package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerMutaGate2Test {

    @Test
    void handleAuthenticationFailureReturnsUnauthorizedResponseWithErrorBody() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleAuthenticationFailure(new AuthenticationException("bad login"));

        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("AUTHENTICATION_FAILED", body.code());
        assertEquals("Invalid credentials or user not found", body.message());
        assertNotNull(body.timestamp());
    }
}
