package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate19Test {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void hasRoleReturnsTrueOnlyForMatchingAuthority() {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                "alice",
                "pw",
                List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER")));
        SecurityContextHolder.getContext().setAuthentication(token);

        AuthenticationHelper helper = new AuthenticationHelper(null);

        assertTrue(helper.hasRole("PRIMARY_USER"));
        assertFalse(helper.hasRole("ADMIN"));
        assertFalse(helper.isAdmin());
    }
}
