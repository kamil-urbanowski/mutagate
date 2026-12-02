package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate12Test {

    @Test
    void getCurrentUsernameReturnsUsernameForAuthenticatedUser() {
        try {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                    "alice", "secret", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER")));
            SecurityContextHolder.getContext().setAuthentication(token);

            AuthenticationHelper helper = new AuthenticationHelper(null);

            assertEquals("alice", helper.getCurrentUsername());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
