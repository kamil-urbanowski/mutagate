package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthenticationHelperMutaGate14Test {

    @Test
    void getCurrentUsernameReturnsAuthenticatedUsername() {
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (InvocationHandler) (proxy, method, args) -> null);
        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice",
                            "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

            assertEquals("alice", helper.getCurrentUsername());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
