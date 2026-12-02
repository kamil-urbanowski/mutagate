package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate13Test {

    @Test
    void getCurrentUsernameReturnsValidUsernameAndRejectsBlankUsername() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertEquals("alice", helper.getCurrentUsername());

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "   ", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            AuthenticationException ex = assertThrows(AuthenticationException.class,
                    helper::getCurrentUsername);
            assertEquals("Invalid username in authentication context", ex.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
