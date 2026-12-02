package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate1Test {

    private void authenticateWithRole(String authority) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "someuser", "pw", List.of(new SimpleGrantedAuthority(authority))));
    }

    @Test
    void canWriteIsTrueOnlyForPrimaryUserOrAdmin() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            authenticateWithRole("ROLE_PRIMARY_USER");
            assertTrue(helper.canWrite());

            authenticateWithRole("ROLE_ADMIN");
            assertTrue(helper.canWrite());

            authenticateWithRole("ROLE_SECONDARY_USER");
            assertFalse(helper.canWrite());

            SecurityContextHolder.clearContext();
            assertFalse(helper.canWrite());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
