package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate11Test {

    @Test
    void getCurrentUsernameReturnsNameWhenAuthenticatedAndThrowsOtherwise() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            // Authenticated: must return the username
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertEquals("alice", helper.getCurrentUsername());

            // Not authenticated: must throw
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("bob", "pw"));
            AuthenticationException ex = assertThrows(AuthenticationException.class,
                    helper::getCurrentUsername);
            assertEquals("User is not authenticated", ex.getMessage());

            // No authentication at all: must throw
            SecurityContextHolder.clearContext();
            AuthenticationException ex2 = assertThrows(AuthenticationException.class,
                    helper::getCurrentUsername);
            assertEquals("User is not authenticated", ex2.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
