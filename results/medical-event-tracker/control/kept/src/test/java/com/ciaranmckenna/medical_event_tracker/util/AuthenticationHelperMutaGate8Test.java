package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate8Test {

    @Test
    void isPrimaryUserReflectsPrimaryUserRoleOnly() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            SecurityContextHolder.clearContext();
            assertFalse(helper.isPrimaryUser(), "no authentication");

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertTrue(helper.isPrimaryUser(), "ROLE_PRIMARY_USER");

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("bob", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertFalse(helper.isPrimaryUser(), "admin only");

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("carol", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_SECONDARY_USER"))));
            assertFalse(helper.isPrimaryUser(), "secondary user");

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("dave", "pw",
                            List.of(new SimpleGrantedAuthority("PRIMARY_USER"))));
            assertFalse(helper.isPrimaryUser(), "missing ROLE_ prefix");

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("erin", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"),
                                    new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertTrue(helper.isPrimaryUser(), "multiple authorities including primary");

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("frank", "pw"));
            assertFalse(helper.isPrimaryUser(), "unauthenticated token");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
