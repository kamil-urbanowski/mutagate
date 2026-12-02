package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate11Test {

    @Test
    void getCurrentUserIdReturnsIdOfLookedUpUserAndFailsWhenNotAuthenticated() {
        final UUID expectedId = UUID.randomUUID();
        final User user = new User();
        user.setId(expectedId);
        user.setUsername("alice");

        final List<String> lookups = new ArrayList<>();
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getName().equals("findByUsername")) {
                lookups.add((String) args[0]);
                return user;
            }
            throw new UnsupportedOperationException(method.getName());
        };
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[]{UserService.class},
                handler);

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.clearContext();
            assertThrows(AuthenticationException.class, helper::getCurrentUserId);
            assertEquals(0, lookups.size());

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw", new ArrayList<>()));

            UUID actual = helper.getCurrentUserId();

            assertEquals(expectedId, actual);
            assertEquals(List.of("alice"), lookups);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
