package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

class JwtAuthenticationFilterMutaGate4Test {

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
            return User.withUsername(username).password("x").authorities("ROLE_USER").build();
        }
    }

    private static Object defaultFor(Class<?> type) {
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
    void setsWebAuthenticationDetailsFromRequest() throws Exception {
        ObjenesisStd objenesis = new ObjenesisStd();
        JwtService jwtService = objenesis.newInstance(StubJwtService.class);
        CustomUserDetailsService uds = objenesis.newInstance(StubUserDetailsService.class);

        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getHeader":
                            return "Authorization".equals(args[0]) ? "Bearer sometoken" : null;
                        case "getRemoteAddr":
                            return "10.1.2.3";
                        case "getSession":
                            return null;
                        default:
                            return defaultFor(method.getReturnType());
                    }
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class},
                (proxy, method, args) -> defaultFor(method.getReturnType()));
        FilterChain chain = (req, res) -> { };

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, uds);

        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, response, chain);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            Object details = auth.getDetails();
            assertNotNull(details);
            assertTrue(details instanceof WebAuthenticationDetails);
            assertEquals("10.1.2.3", ((WebAuthenticationDetails) details).getRemoteAddress());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
