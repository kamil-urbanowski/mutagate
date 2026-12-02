package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterMutaGate4Test {

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return false;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == double.class) {
            return 0.0d;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }

    @Test
    void validTokenAndEnabledUserAuthenticatesRequest() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            User user = new User();
            user.setUsername("alice");
            user.setRole(User.Role.PRIMARY_USER);
            user.setEnabled(true);

            JwtService jwtService = proxy(JwtService.class, (p, m, a) -> {
                switch (m.getName()) {
                    case "extractUsername":
                        return "alice";
                    case "isTokenValid":
                        return true;
                    default:
                        return defaultValue(m.getReturnType());
                }
            });

            UserService userService = proxy(UserService.class, (p, m, a) -> {
                if (m.getName().equals("findByUsername")) {
                    return user;
                }
                return defaultValue(m.getReturnType());
            });

            HttpServletRequest request = proxy(HttpServletRequest.class, (p, m, a) -> {
                switch (m.getName()) {
                    case "getHeader":
                        return "Authorization".equals(a[0]) ? "Bearer some.jwt.token" : null;
                    case "getDispatcherType":
                        return DispatcherType.REQUEST;
                    default:
                        return defaultValue(m.getReturnType());
                }
            });

            HttpServletResponse response =
                    proxy(HttpServletResponse.class, (p, m, a) -> defaultValue(m.getReturnType()));

            AtomicInteger chainCalls = new AtomicInteger();
            FilterChain chain = proxy(FilterChain.class, (p, m, a) -> {
                chainCalls.incrementAndGet();
                return null;
            });

            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userService);
            filter.doFilter(request, response, chain);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertSame(user, auth.getPrincipal());
            assertTrue(auth.getAuthorities().stream()
                    .anyMatch(g -> "ROLE_PRIMARY_USER".equals(g.getAuthority())));
            assertEquals(1, chainCalls.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
