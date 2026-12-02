package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate9Test {

    @Test
    void isAdminReflectsAdminRoleAcrossAuthenticationStates() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            // No authentication
            SecurityContextHolder.clearContext();
            assertFalse(helper.isAdmin());

            // Admin role, authenticated
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertTrue(helper.isAdmin());

            // Other role only
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("user", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertFalse(helper.isAdmin());

            // Authority without ROLE_ prefix does not match
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("user", "pw",
                            List.of(new SimpleGrantedAuthority("ADMIN"))));
            assertFalse(helper.isAdmin());

            // Admin among multiple authorities
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("multi", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"),
                                    new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertTrue(helper.isAdmin());

            // Admin role but unauthenticated token (no authorities constructor => not authenticated)
            UsernamePasswordAuthenticationToken unauthenticated =
                    new UsernamePasswordAuthenticationToken("admin", "pw");
            SecurityContextHolder.getContext().setAuthentication(unauthenticated);
            assertFalse(helper.isAdmin());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
