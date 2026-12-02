package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class AuthenticationHelperMutaGate7Test {

    @Test
    void constructorStoresUserServiceUsedForUserLookup() {
        User expected = new User();
        expected.setId(UUID.randomUUID());
        expected.setUsername("alice");

        AtomicReference<String> requestedUsername = new AtomicReference<>();

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        requestedUsername.set((String) args[0]);
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

            User actual = helper.getCurrentUser();

            assertSame(expected, actual);
            assertEquals("alice", requestedUsername.get());
            assertEquals(expected.getId(), helper.getCurrentUserId());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
