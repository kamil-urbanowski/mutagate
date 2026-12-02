package com.ciaranmckenna.medical_event_tracker.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationHelperMutaGate9Test {

    @Test
    void getCurrentUserIdReturnsIdOfAuthenticatedUser() {
        UUID expectedId = UUID.randomUUID();
        User user = new User();
        user.setId(expectedId);
        user.setUsername("alice");

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername") && "alice".equals(args[0])) {
                        return user;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));

            UUID actual = helper.getCurrentUserId();

            assertEquals(expectedId, actual);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
