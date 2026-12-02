package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate1Test {

    @Test
    void getCurrentUserHandlesAllAuthenticationStates() {
        AtomicReference<String> lastUsername = new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();
        AtomicBoolean fail = new AtomicBoolean(false);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("alice");

        UserService userService = (UserService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        calls.incrementAndGet();
                        lastUsername.set((String) args[0]);
                        if (fail.get()) {
                            throw new IllegalStateException("not found");
                        }
                        return user;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            // No authentication at all
            SecurityContextHolder.clearContext();
            AuthenticationException noAuth =
                    assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("User is not authenticated", noAuth.getMessage());

            // Unauthenticated token
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw"));
            AuthenticationException notAuthenticated =
                    assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("User is not authenticated", notAuthenticated.getMessage());
            assertEquals(0, calls.get());

            // Blank username
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "   ", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            AuthenticationException blank =
                    assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("Invalid authentication context", blank.getMessage());
            assertEquals(0, calls.get());

            // Authenticated: returns user from service using the authentication name
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));
            assertSame(user, helper.getCurrentUser());
            assertEquals("alice", lastUsername.get());
            assertEquals(1, calls.get());

            // Service failure is wrapped
            fail.set(true);
            AuthenticationException wrapped =
                    assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("Failed to retrieve user information", wrapped.getMessage());
            assertEquals(2, calls.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
