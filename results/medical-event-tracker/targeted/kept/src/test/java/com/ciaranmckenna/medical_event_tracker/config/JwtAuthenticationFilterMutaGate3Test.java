package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterMutaGate3Test {

    @Test
    void validTokenWithNoExistingAuthenticationPopulatesSecurityContext() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            User user = new User();
            user.setUsername("alice");
            user.setRole(User.Role.PRIMARY_USER);
            user.setEnabled(true);

            JwtService jwtService = (JwtService) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[]{JwtService.class},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "extractUsername":
                                return "alice";
                            case "isTokenValid":
                                return true;
                            case "isTokenExpired":
                                return false;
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
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth, "authentication should be set for a valid token");
            assertSame(user, auth.getPrincipal());
            assertEquals(1, auth.getAuthorities().size());
            assertTrue(auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PRIMARY_USER")));
            assertNotNull(chain.getRequest(), "filter chain should continue");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
