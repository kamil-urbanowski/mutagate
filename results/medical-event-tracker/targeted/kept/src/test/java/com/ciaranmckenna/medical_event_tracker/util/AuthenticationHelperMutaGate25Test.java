package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate25Test {

    @Test
    void hasRoleReturnsTrueOnlyForMatchingAuthority() {
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "someuser",
                            "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_SECONDARY_USER"))));

            AuthenticationHelper helper = new AuthenticationHelper(null);

            assertTrue(helper.hasRole("SECONDARY_USER"));
            assertFalse(helper.hasRole("ADMIN"));
            assertFalse(helper.isAdmin());
            assertFalse(helper.canWrite());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
