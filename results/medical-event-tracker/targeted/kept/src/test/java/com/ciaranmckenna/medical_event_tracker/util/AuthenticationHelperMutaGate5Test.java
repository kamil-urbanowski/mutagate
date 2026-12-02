package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate5Test {

    @Test
    void getCurrentUserRequiresAuthenticatedContext() {
        User expected = new User();
        expected.setId(UUID.randomUUID());
        expected.setUsername("alice");

        List<String> lookups = new ArrayList<>();
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        lookups.add((String) args[0]);
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            // Authenticated token: must return the user
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            assertSame(expected, helper.getCurrentUser());

            // Unauthenticated token: must throw without looking up the user
            lookups.clear();
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw"));
            assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertSame(0, lookups.size());

            // No authentication at all: must throw
            SecurityContextHolder.clearContext();
            assertThrows(AuthenticationException.class, helper::getCurrentUser);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
