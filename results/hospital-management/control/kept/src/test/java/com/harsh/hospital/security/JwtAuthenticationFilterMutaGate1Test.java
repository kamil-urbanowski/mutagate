package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

class JwtAuthenticationFilterMutaGate1Test {

    static class StubJwtService extends JwtService {
        String receivedToken;

        private StubJwtService() {
            super(null);
        }

        @Override
        public String extractUsername(String token) {
            receivedToken = token;
            return "alice";
        }
    }

    static class StubUserDetailsService extends CustomUserDetailsService {
        String requestedUsername;
        UserDetails toReturn;

        private StubUserDetailsService() {
            super(null);
        }

        @Override
        public UserDetails loadUserByUsername(String username) {
            requestedUsername = username;
            return toReturn;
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
    void validBearerTokenAuthenticatesUserAndContinuesChain() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            ObjenesisStd objenesis = new ObjenesisStd();
            StubJwtService jwtService = objenesis.newInstance(StubJwtService.class);
            StubUserDetailsService userDetailsService =
                    objenesis.newInstance(StubUserDetailsService.class);
            UserDetails user = new User(
                    "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_DOCTOR")));
            userDetailsService.toReturn = user;

            HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[] {HttpServletRequest.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("getHeader")
                                && "Authorization".equals(args[0])) {
                            return "Bearer my.jwt.token";
                        }
                        return defaultValue(method.getReturnType());
                    });
            HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[] {HttpServletResponse.class},
                    (proxy, method, args) -> defaultValue(method.getReturnType()));

            AtomicInteger chainCalls = new AtomicInteger();
            FilterChain chain = (req, res) -> chainCalls.incrementAndGet();

            JwtAuthenticationFilter filter =
                    new JwtAuthenticationFilter(jwtService, userDetailsService);
            filter.doFilterInternal(request, response, chain);

            assertEquals("my.jwt.token", jwtService.receivedToken);
            assertEquals("alice", userDetailsService.requestedUsername);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertInstanceOf(UsernamePasswordAuthenticationToken.class, auth);
            assertSame(user, auth.getPrincipal());
            assertNull(auth.getCredentials());
            assertTrue(auth.isAuthenticated());
            assertEquals(1, auth.getAuthorities().size());
            assertTrue(auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_DOCTOR")));
            assertInstanceOf(WebAuthenticationDetails.class, auth.getDetails());
            assertEquals(1, chainCalls.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
