package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerMutaGate6Test {

    @Test
    void handleUserRegistrationReturnsBadRequestWithGenericErrorBody() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleUserRegistration(new UserRegistrationException("email already taken"));

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("REGISTRATION_FAILED", body.code());
        assertEquals("User registration failed due to invalid data", body.message());
        assertNotNull(body.timestamp());
    }
}
