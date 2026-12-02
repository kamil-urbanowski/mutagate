package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerMutaGate4Test {

    @Test
    void handleUserRegistration_returnsBadRequestWithGenericMessageAndDoesNotLeakDetails() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        String secret = "email secret@example.com already exists";
        UserRegistrationException ex = new UserRegistrationException(secret);

        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUserRegistration(ex);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("REGISTRATION_FAILED", body.code());
        assertEquals("User registration failed due to invalid data", body.message());
        assertFalse(body.message().contains("secret@example.com"));

        assertNotNull(body.timestamp());
        assertFalse(body.timestamp().isBefore(before));
        assertTrue(!body.timestamp().isAfter(after));
    }
}
