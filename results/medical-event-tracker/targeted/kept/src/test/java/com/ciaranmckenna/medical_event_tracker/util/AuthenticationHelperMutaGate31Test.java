package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate31Test {

    @Test
    void requireWritePermissionThrowsOnlyWhenUserCannotWrite() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertDoesNotThrow(helper::requireWritePermission);

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("primary", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertDoesNotThrow(helper::requireWritePermission);

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("secondary", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_SECONDARY_USER"))));
            AuthenticationException ex = assertThrows(AuthenticationException.class,
                    helper::requireWritePermission);
            assertEquals("Insufficient permissions for write operations", ex.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
