package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerMutaGate2Test {

    @Test
    void handleAuthenticationFailureReturnsGenericUnauthorizedResponseWithoutLeakingDetails() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        Exception[] exceptions = new Exception[] {
            new AuthenticationException("secret-auth-detail"),
            new BadCredentialsException("secret-bad-credentials-detail"),
            new UsernameNotFoundException("secret-username-detail"),
            new AuthenticationException()
        };

        for (Exception ex : exceptions) {
            LocalDateTime before = LocalDateTime.now();
            ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleAuthenticationFailure(ex);
            LocalDateTime after = LocalDateTime.now();

            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
            GlobalExceptionHandler.ErrorResponse body = response.getBody();
            assertNotNull(body);
            assertEquals("AUTHENTICATION_FAILED", body.code());
            assertEquals("Invalid credentials or user not found", body.message());
            assertFalse(body.message().contains("secret"));

            assertNotNull(body.timestamp());
            assertFalse(body.timestamp().isBefore(before));
            assertTrue(!body.timestamp().isAfter(after));
        }
    }
}
