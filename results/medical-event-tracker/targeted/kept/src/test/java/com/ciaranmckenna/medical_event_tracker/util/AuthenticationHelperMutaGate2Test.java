package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate2Test {

    private void authenticateWith(String... roles) {
        List<SimpleGrantedAuthority> authorities = java.util.Arrays.stream(roles)
                .map(SimpleGrantedAuthority::new)
                .toList();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("someone", "pw", authorities));
    }

    @Test
    void canWriteReflectsPrimaryUserAndAdminRolesOnly() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            SecurityContextHolder.clearContext();
            assertFalse(helper.canWrite());

            authenticateWith("ROLE_PRIMARY_USER");
            assertTrue(helper.canWrite());

            authenticateWith("ROLE_ADMIN");
            assertTrue(helper.canWrite());

            authenticateWith("ROLE_SECONDARY_USER");
            assertFalse(helper.canWrite());

            authenticateWith("ROLE_PRIMARY_USER", "ROLE_ADMIN");
            assertTrue(helper.canWrite());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
