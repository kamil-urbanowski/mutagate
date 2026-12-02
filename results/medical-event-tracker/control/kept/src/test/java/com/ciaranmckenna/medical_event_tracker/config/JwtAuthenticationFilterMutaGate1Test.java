package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class JwtAuthenticationFilterMutaGate1Test {

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive() || type == void.class) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        return 0d;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void validBearerTokenForEnabledUserAuthenticatesAndContinuesChain() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            User user = new User();
            user.setUsername("alice");
            user.setEnabled(true);
            user.setRole(User.Role.ADMIN);

            List<String> extractedTokens = new ArrayList<>();
            List<String> validatedArgs = new ArrayList<>();
            List<String> lookedUp = new ArrayList<>();

            JwtService jwtService = proxy(JwtService.class, (p, m, a) -> {
                if (m.getName().equals("extractUsername")) {
                    extractedTokens.add((String) a[0]);
                    return "alice";
                }
                if (m.getName().equals("isTokenValid")) {
                    validatedArgs.add(a[0] + "|" + a[1]);
                    return true;
                }
                return defaultValue(m.getReturnType());
            });

            UserService userService = proxy(UserService.class, (p, m, a) -> {
                if (m.getName().equals("findByUsername")) {
                    lookedUp.add((String) a[0]);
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

            List<Object[]> chainCalls = new ArrayList<>();
            FilterChain chain = proxy(FilterChain.class, (p, m, a) -> {
                if (m.getName().equals("doFilter")) {
                    chainCalls.add(a);
                }
                return null;
            });

            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userService);
            filter.doFilterInternal(request, response, chain);

            assertEquals(List.of("token123"), extractedTokens);
            assertEquals(List.of("alice"), lookedUp);
            assertEquals(List.of("token123|alice"), validatedArgs);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertInstanceOf(UsernamePasswordAuthenticationToken.class, auth);
            assertSame(user, auth.getPrincipal());
            assertNull(auth.getCredentials());
            assertEquals(List.of("ROLE_ADMIN"),
                    auth.getAuthorities().stream().map(g -> g.getAuthority()).collect(Collectors.toList()));
            assertNotNull(auth.getDetails());
            assertEquals(true, auth.isAuthenticated());

            assertEquals(1, chainCalls.size());
            assertSame(request, chainCalls.get(0)[0]);
            assertSame(response, chainCalls.get(0)[1]);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
