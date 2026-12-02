package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate16Test {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void hasRoleReturnsTrueOnlyForAuthenticatedUserWithRole() {
        AuthenticationHelper helper = new AuthenticationHelper(null);

        UsernamePasswordAuthenticationToken authenticated = new UsernamePasswordAuthenticationToken(
                "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        SecurityContextHolder.getContext().setAuthentication(authenticated);
        assertTrue(helper.hasRole("ADMIN"));
        assertFalse(helper.hasRole("PRIMARY_USER"));

        UsernamePasswordAuthenticationToken unauthenticated =
                new UsernamePasswordAuthenticationToken("alice", "pw");
        SecurityContextHolder.getContext().setAuthentication(unauthenticated);
        assertFalse(helper.hasRole("ADMIN"));

        SecurityContextHolder.clearContext();
        assertFalse(helper.hasRole("ADMIN"));
    }
}
