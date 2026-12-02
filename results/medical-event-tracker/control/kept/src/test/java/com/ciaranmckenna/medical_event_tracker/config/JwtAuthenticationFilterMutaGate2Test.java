package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterMutaGate2Test {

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
            return 0d;
        }
        if (type == float.class) {
            return 0f;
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
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                JwtAuthenticationFilterMutaGate2Test.class.getClassLoader(),
                new Class<?>[] {type},
                (p, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "toString":
                                return "proxy";
                            case "hashCode":
                                return System.identityHashCode(p);
                            case "equals":
                                return p == args[0];
                            default:
                                return null;
                        }
                    }
                    return handler.invoke(p, method, args);
                });
    }

    @Test
    void constructorStoresServicesAndFilterUsesThemToAuthenticate() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            List<String> calls = new ArrayList<>();

            User user = new User();
            user.setUsername("alice");
            user.setRole(User.Role.ADMIN);
            user.setEnabled(true);

            JwtService jwtService = proxy(JwtService.class, (p, m, a) -> {
                calls.add("jwt." + m.getName());
                if (m.getName().equals("extractUsername")) {
                    return "alice";
                }
                if (m.getName().equals("isTokenValid")) {
                    return true;
                }
                return defaultValue(m.getReturnType());
            });

            UserService userService = proxy(UserService.class, (p, m, a) -> {
                calls.add("user." + m.getName() + ":" + (a == null ? "" : a[0]));
                if (m.getName().equals("findByUsername")) {
                    return user;
                }
                return defaultValue(m.getReturnType());
            });

            HttpServletRequest request = proxy(HttpServletRequest.class, (p, m, a) -> {
                if (m.getName().equals("getHeader") && "Authorization".equals(a[0])) {
                    return "Bearer token123";
                }
                return defaultValue(m.getReturnType());
            });

            HttpServletResponse response = proxy(HttpServletResponse.class,
                    (p, m, a) -> defaultValue(m.getReturnType()));

            int[] chainCalls = {0};
            FilterChain chain = proxy(FilterChain.class, (p, m, a) -> {
                chainCalls[0]++;
                return null;
            });

            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userService);
            filter.doFilterInternal(request, response, chain);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertSame(user, auth.getPrincipal());
            assertEquals(1, auth.getAuthorities().size());
            assertEquals("ROLE_ADMIN", auth.getAuthorities().iterator().next().getAuthority());
            assertTrue(calls.contains("jwt.extractUsername"));
            assertTrue(calls.contains("jwt.isTokenValid"));
            assertTrue(calls.contains("user.findByUsername:alice"));
            assertEquals(1, chainCalls[0]);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
