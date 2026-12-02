package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerMutaGate5Test {

    @Test
    void handleAccessDeniedReturnsForbiddenWithGenericMessageAndDoesNotLeakDetails() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        AccessDeniedException ex = new AccessDeniedException("secret-internal-detail");

        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleAccessDenied(ex);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("ACCESS_DENIED", body.code());
        assertEquals("Insufficient permissions to access this resource", body.message());
        assertFalse(body.message().contains("secret-internal-detail"));

        assertNotNull(body.timestamp());
        assertFalse(body.timestamp().isBefore(before));
        assertFalse(body.timestamp().isAfter(after));
        assertTrue(!body.timestamp().isAfter(LocalDateTime.now()));
    }
}
