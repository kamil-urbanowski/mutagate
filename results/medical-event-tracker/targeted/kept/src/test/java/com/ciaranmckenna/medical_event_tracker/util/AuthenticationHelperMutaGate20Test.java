package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate20Test {

    @Test
    void isAdminReturnsTrueForAdminRole() {
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "admin",
                            "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

            AuthenticationHelper helper = new AuthenticationHelper(null);

            assertTrue(helper.isAdmin());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
