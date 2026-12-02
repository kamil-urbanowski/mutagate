package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate4Test {

    @Test
    void getCurrentUserReturnsUserWhenAuthenticatedAndThrowsWhenNoAuthentication() {
        User expected = new User("alice", "alice@example.com", "pw", "Alice", "Smith");

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername") && "alice".equals(args[0])) {
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.clearContext();
            assertThrows(AuthenticationException.class, helper::getCurrentUser);

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw", List.of()));
            assertSame(expected, helper.getCurrentUser());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
