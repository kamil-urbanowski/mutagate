package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate23Test {

    @Test
    void isPrimaryUserReflectsRoleOfAuthenticatedUser() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "bob", "pw", List.of(new SimpleGrantedAuthority("ROLE_SECONDARY_USER"))));
            assertFalse(helper.isPrimaryUser());

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertTrue(helper.isPrimaryUser());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
