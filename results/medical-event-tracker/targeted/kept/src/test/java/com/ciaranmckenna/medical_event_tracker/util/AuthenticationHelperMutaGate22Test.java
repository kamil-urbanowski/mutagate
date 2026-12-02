package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate22Test {

    @Test
    void isPrimaryUserReturnsTrueForPrimaryUserRole() {
        InvocationHandler handler = (proxy, method, args) -> null;
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                handler);
        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice",
                            "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));

            assertTrue(helper.isPrimaryUser());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
