package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthenticationHelperMutaGate6Test {

    @Test
    void getCurrentUserAcceptsValidUsernameAndRejectsBlankUsername() {
        User expected = new User();
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        return expected;
                    }
                    return null;
                });
        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw", Collections.emptyList()));
            assertSame(expected, helper.getCurrentUser());

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("   ", "pw", Collections.emptyList()));
            AuthenticationException ex = assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("Invalid authentication context", ex.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
