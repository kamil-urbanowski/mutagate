package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate24Test {

    @Test
    void hasRoleReturnsTrueOnlyForMatchingAuthority() {
        AuthenticationHelper helper = new AuthenticationHelper((UserService) null);
        try {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                    "alice", "pw",
                    List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
            SecurityContextHolder.getContext().setAuthentication(token);

            assertTrue(helper.hasRole("ADMIN"));
            assertFalse(helper.hasRole("PRIMARY_USER"));
            assertTrue(helper.isAdmin());
            assertFalse(helper.isPrimaryUser());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
