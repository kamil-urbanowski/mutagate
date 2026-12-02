package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate3Test {

    @Test
    void canWriteReturnsFalseForSecondaryUser() {
        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "secondary",
                            "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_SECONDARY_USER"))));

            AuthenticationHelper helper = new AuthenticationHelper(null);

            assertFalse(helper.canWrite());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
