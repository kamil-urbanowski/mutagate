package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate15Test {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void hasRoleReflectsAuthenticationState() {
        AuthenticationHelper helper = new AuthenticationHelper(null);

        // No authentication at all
        SecurityContextHolder.clearContext();
        assertFalse(helper.hasRole("ADMIN"));

        // Authenticated user with the role
        UsernamePasswordAuthenticationToken authenticated = new UsernamePasswordAuthenticationToken(
                "user", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authenticated);
        assertTrue(authenticated.isAuthenticated());
        assertTrue(helper.hasRole("ADMIN"));
        assertFalse(helper.hasRole("PRIMARY_USER"));

        // Same authorities but not authenticated
        UsernamePasswordAuthenticationToken notAuthenticated = new UsernamePasswordAuthenticationToken(
                "user", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        notAuthenticated.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(notAuthenticated);
        assertFalse(helper.hasRole("ADMIN"));
    }
}
