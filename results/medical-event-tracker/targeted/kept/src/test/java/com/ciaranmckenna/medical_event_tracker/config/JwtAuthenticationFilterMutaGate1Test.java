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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class JwtAuthenticationFilterMutaGate1Test {

    @Test
    void headerHandlingDistinguishesMissingFromBearer() throws Exception {
        AtomicInteger extractCalls = new AtomicInteger();

        User user = new User();
        user.setUsername("bob");
        user.setRole(User.Role.PRIMARY_USER);
        user.setEnabled(true);

        JwtService jwtService = (JwtService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{JwtService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "extractUsername":
                            extractCalls.incrementAndGet();
                            return "bob";
                        case "isTokenValid":
                            return true;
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

        try {
            // Case 1: no Authorization header -> pass through, no JWT processing
            SecurityContextHolder.clearContext();
            AtomicInteger chainCalls1 = new AtomicInteger();
            filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
                    (req, res) -> chainCalls1.incrementAndGet());
            assertEquals(1, chainCalls1.get());
            assertEquals(0, extractCalls.get());
            assertNull(SecurityContextHolder.getContext().getAuthentication());

            // Case 2: valid Bearer header -> authentication established
            SecurityContextHolder.clearContext();
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer some.jwt.token");
            AtomicInteger chainCalls2 = new AtomicInteger();
            filter.doFilter(request, new MockHttpServletResponse(),
                    (req, res) -> chainCalls2.incrementAndGet());
            assertEquals(1, chainCalls2.get());
            assertEquals(1, extractCalls.get());
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertSame(user, auth.getPrincipal());

            // Case 3: non-Bearer header -> pass through without JWT processing
            SecurityContextHolder.clearContext();
            MockHttpServletRequest basic = new MockHttpServletRequest();
            basic.addHeader("Authorization", "Basic abc123");
            AtomicInteger chainCalls3 = new AtomicInteger();
            filter.doFilter(basic, new MockHttpServletResponse(),
                    (req, res) -> chainCalls3.incrementAndGet());
            assertEquals(1, chainCalls3.get());
            assertEquals(1, extractCalls.get());
            assertNull(SecurityContextHolder.getContext().getAuthentication());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
