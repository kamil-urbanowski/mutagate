package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.ciaranmckenna.medical_event_tracker.service.UserService;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate18Test {

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void hasRoleReturnsFalseWhenNotAuthenticated() {
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> null);
        AuthenticationHelper helper = new AuthenticationHelper(userService);

        // Case 1: no authentication in context
        SecurityContextHolder.clearContext();
        assertFalse(helper.hasRole("ADMIN"));

        // Case 2: unauthenticated token (two-arg constructor sets authenticated=false)
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pw"));
        assertFalse(helper.hasRole("ADMIN"));
    }
}
