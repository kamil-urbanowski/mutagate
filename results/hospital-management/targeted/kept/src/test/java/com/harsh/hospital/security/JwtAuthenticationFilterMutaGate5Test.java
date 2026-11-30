package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtAuthenticationFilterMutaGate5Test {

    static class StubJwtService extends JwtService {
        StubJwtService() {
            super(null);
        }

        @Override
        public String extractUsername(String token) {
            return "alice";
        }
    }

    static class StubUserDetailsService extends CustomUserDetailsService {
        StubUserDetailsService() {
            super(null);
        }

        @Override
        public UserDetails loadUserByUsername(String username) {
            return User.withUsername(username).password("pw").authorities("ROLE_USER").build();
        }
    }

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
        return null;
    }

    @Test
    void validBearerTokenPopulatesSecurityContext() throws Exception {
        ObjenesisStd objenesis = new ObjenesisStd();
        JwtService jwtService = objenesis.newInstance(StubJwtService.class);
        CustomUserDetailsService uds = objenesis.newInstance(StubUserDetailsService.class);

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, uds);

        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getHeader")
                            && "Authorization".equals(args[0])) {
                        return "Bearer some.jwt.token";
                    }
                    return defaultValue(method.getReturnType());
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class},
                (proxy, method, args) -> defaultValue(method.getReturnType()));

        AtomicInteger chainCalls = new AtomicInteger();
        FilterChain chain = (req, res) -> chainCalls.incrementAndGet();

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, chain);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertTrue(auth.isAuthenticated());
            assertEquals("alice", ((UserDetails) auth.getPrincipal()).getUsername());
            assertEquals(1, chainCalls.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
