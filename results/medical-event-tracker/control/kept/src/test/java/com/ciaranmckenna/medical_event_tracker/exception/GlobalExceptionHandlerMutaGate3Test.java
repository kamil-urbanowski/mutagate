package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerMutaGate3Test {

    @Test
    void handleGenericExceptionReturnsInternalServerErrorWithoutLeakingDetails() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        String secret = "secret-db-password-leak";
        Exception ex = new RuntimeException(secret, new IllegalStateException("inner cause"));

        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleGenericException(ex);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("INTERNAL_SERVER_ERROR", body.code());
        assertEquals("An unexpected error occurred. Please try again later.", body.message());
        assertFalse(body.message().contains(secret));
        assertFalse(body.code().contains(secret));

        assertNotNull(body.timestamp());
        assertFalse(body.timestamp().isBefore(before));
        assertFalse(body.timestamp().isAfter(after));
        assertTrue(response.getHeaders().isEmpty());
    }
}
