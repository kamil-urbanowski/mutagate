package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterMutaGate6Test {

    @Test
    void validTokenSetsAuthenticationWithWebAuthenticationDetails() throws Exception {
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
            request.setRemoteAddr("10.1.2.3");
            MockHttpServletResponse response = new MockHttpServletResponse();

            final boolean[] chained = {false};
            filter.doFilterInternal(request, response, (req, res) -> chained[0] = true);

            assertTrue(chained[0]);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertEquals(user, auth.getPrincipal());
            assertNotNull(auth.getDetails());
            WebAuthenticationDetails details = assertInstanceOf(WebAuthenticationDetails.class, auth.getDetails());
            assertEquals("10.1.2.3", details.getRemoteAddress());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
