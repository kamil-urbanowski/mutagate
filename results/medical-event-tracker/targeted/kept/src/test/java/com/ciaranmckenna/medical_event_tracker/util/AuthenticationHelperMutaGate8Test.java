package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AuthenticationHelperMutaGate8Test {

    @Test
    void getCurrentUserReturnsUserFromUserService() {
        User expected = new User("alice", "alice@example.com", "pw", "Alice", "Smith");

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername") && "alice".equals(args[0])) {
                        return expected;
                    }
                    return null;
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw", Collections.emptyList()));

            User actual = helper.getCurrentUser();

            assertNotNull(actual);
            assertSame(expected, actual);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
