package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate10Test {

    @Test
    void canWriteDependsOnPrimaryUserOrAdminRoleAndAuthentication() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            SecurityContextHolder.clearContext();
            assertFalse(helper.canWrite(), "no authentication");

            SecurityContextHolder.getContext().setAuthentication(
                    new TestingAuthenticationToken("u", "p", "ROLE_PRIMARY_USER"));
            assertTrue(helper.canWrite(), "primary user");

            SecurityContextHolder.getContext().setAuthentication(
                    new TestingAuthenticationToken("u", "p", "ROLE_ADMIN"));
            assertTrue(helper.canWrite(), "admin");

            SecurityContextHolder.getContext().setAuthentication(
                    new TestingAuthenticationToken("u", "p", "ROLE_PRIMARY_USER", "ROLE_ADMIN"));
            assertTrue(helper.canWrite(), "both roles");

            SecurityContextHolder.getContext().setAuthentication(
                    new TestingAuthenticationToken("u", "p", "ROLE_SECONDARY_USER"));
            assertFalse(helper.canWrite(), "secondary user");

            TestingAuthenticationToken notAuthenticated =
                    new TestingAuthenticationToken("u", "p", "ROLE_ADMIN", "ROLE_PRIMARY_USER");
            notAuthenticated.setAuthenticated(false);
            SecurityContextHolder.getContext().setAuthentication(notAuthenticated);
            assertFalse(helper.canWrite(), "unauthenticated token with write roles");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
