package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate3Test {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void hasRoleBehavior() {
        AuthenticationHelper helper = new AuthenticationHelper((UserService) null);

        // No authentication in context
        SecurityContextHolder.clearContext();
        assertFalse(helper.hasRole("ADMIN"));

        // Authenticated with matching authority
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("bob", "pw",
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"),
                                new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
        assertTrue(helper.hasRole("ADMIN"));
        assertTrue(helper.hasRole("PRIMARY_USER"));

        // Role not held
        assertFalse(helper.hasRole("SECONDARY_USER"));

        // Prefix is added by the method: passing "ROLE_ADMIN" looks for "ROLE_ROLE_ADMIN"
        assertFalse(helper.hasRole("ROLE_ADMIN"));

        // Case-sensitive match
        assertFalse(helper.hasRole("admin"));

        // Authority without ROLE_ prefix does not match
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("bob", "pw",
                        List.of(new SimpleGrantedAuthority("ADMIN"))));
        assertFalse(helper.hasRole("ADMIN"));

        // Not authenticated, even with matching authority
        TestingAuthenticationToken unauthenticated = new TestingAuthenticationToken("bob", "pw", "ROLE_ADMIN");
        unauthenticated.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(unauthenticated);
        assertFalse(helper.hasRole("ADMIN"));

        // Authenticated with no authorities
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("bob", "pw", List.of()));
        assertFalse(helper.hasRole("ADMIN"));
    }
}
