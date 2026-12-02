package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterMutaGate2Test {

    @Test
    void validTokenWithEmptySecurityContextAuthenticatesUser() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            User user = new User();
            user.setUsername("alice");
            user.setRole(User.Role.ADMIN);
            user.setEnabled(true);

            JwtService jwtService = (JwtService) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[]{JwtService.class},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "extractUsername":
                                return "alice";
                            case "isTokenValid":
                                return Boolean.TRUE;
                            default:
                                return null;
                        }
                    });

            UserService userService = (UserService) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[]{UserService.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("findByUsername")) {
                            return user;
                        }
                        return null;
                    });

            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userService);

            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer some.jwt.token");
            MockHttpServletResponse response = new MockHttpServletResponse();

            AtomicInteger chainCalls = new AtomicInteger();
            filter.doFilter(request, response, (req, res) -> chainCalls.incrementAndGet());

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertSame(user, auth.getPrincipal());
            assertTrue(auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
            assertEquals(1, chainCalls.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
