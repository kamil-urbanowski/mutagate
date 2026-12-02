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

class AuthenticationHelperMutaGate5Test {

    private static final String EXPECTED_MESSAGE = "Insufficient permissions for write operations";

    @Test
    void requireWritePermissionAllowsOnlyPrimaryUserAndAdminWithAuthenticatedContext() {
        AuthenticationHelper helper = new AuthenticationHelper(null);
        try {
            // No authentication at all
            SecurityContextHolder.clearContext();
            AuthenticationException noAuth =
                    assertThrows(AuthenticationException.class, helper::requireWritePermission);
            assertEquals(EXPECTED_MESSAGE, noAuth.getMessage());

            // Primary user is allowed
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("primary", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertDoesNotThrow(helper::requireWritePermission);

            // Admin is allowed
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertDoesNotThrow(helper::requireWritePermission);

            // Secondary user is denied
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("secondary", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_SECONDARY_USER"))));
            AuthenticationException secondary =
                    assertThrows(AuthenticationException.class, helper::requireWritePermission);
            assertEquals(EXPECTED_MESSAGE, secondary.getMessage());

            // Authority without ROLE_ prefix is not recognised
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("noprefix", "pw",
                            List.of(new SimpleGrantedAuthority("ADMIN"))));
            assertThrows(AuthenticationException.class, helper::requireWritePermission);

            // Unauthenticated token is denied even if it would carry admin authority
            UsernamePasswordAuthenticationToken unauthenticated =
                    new UsernamePasswordAuthenticationToken("ghost", "pw");
            SecurityContextHolder.getContext().setAuthentication(unauthenticated);
            AuthenticationException unauth =
                    assertThrows(AuthenticationException.class, helper::requireWritePermission);
            assertEquals(EXPECTED_MESSAGE, unauth.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
