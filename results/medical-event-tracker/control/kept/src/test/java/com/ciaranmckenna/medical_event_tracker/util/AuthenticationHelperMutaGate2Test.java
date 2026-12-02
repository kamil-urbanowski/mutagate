package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate2Test {

    @Test
    void getCurrentUsernameHandlesAllAuthenticationStates() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            // No authentication at all
            SecurityContextHolder.clearContext();
            AuthenticationException noAuth =
                    assertThrows(AuthenticationException.class, helper::getCurrentUsername);
            assertEquals("User is not authenticated", noAuth.getMessage());

            // Authentication present but not marked authenticated
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw"));
            AuthenticationException notAuthenticated =
                    assertThrows(AuthenticationException.class, helper::getCurrentUsername);
            assertEquals("User is not authenticated", notAuthenticated.getMessage());

            // Authenticated but whitespace-only username
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("   ", "pw", Collections.emptyList()));
            AuthenticationException blank =
                    assertThrows(AuthenticationException.class, helper::getCurrentUsername);
            assertEquals("Invalid username in authentication context", blank.getMessage());

            // Authenticated but empty username
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("", "pw", Collections.emptyList()));
            AuthenticationException empty =
                    assertThrows(AuthenticationException.class, helper::getCurrentUsername);
            assertEquals("Invalid username in authentication context", empty.getMessage());

            // Valid authenticated user: returned as-is (not trimmed)
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(" bob ", "pw", Collections.emptyList()));
            assertEquals(" bob ", helper.getCurrentUsername());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
