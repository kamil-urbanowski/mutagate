package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate7Test {

    private static class StubAuthentication implements Authentication {
        private final String name;

        StubAuthentication(String name) {
            this.name = name;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return Collections.emptyList();
        }

        @Override
        public Object getCredentials() {
            return null;
        }

        @Override
        public Object getDetails() {
            return null;
        }

        @Override
        public Object getPrincipal() {
            return name;
        }

        @Override
        public boolean isAuthenticated() {
            return true;
        }

        @Override
        public void setAuthenticated(boolean isAuthenticated) {
        }

        @Override
        public String getName() {
            return name;
        }
    }

    @Test
    void getCurrentUserValidatesUsername() {
        User user = new User();
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        return user;
                    }
                    return null;
                });
        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(new StubAuthentication("alice"));
            assertSame(user, helper.getCurrentUser());

            SecurityContextHolder.getContext().setAuthentication(new StubAuthentication("   "));
            AuthenticationException blank = assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("Invalid authentication context", blank.getMessage());

            SecurityContextHolder.getContext().setAuthentication(new StubAuthentication(""));
            AuthenticationException empty = assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("Invalid authentication context", empty.getMessage());

            SecurityContextHolder.getContext().setAuthentication(new StubAuthentication(null));
            AuthenticationException nullName = assertThrows(AuthenticationException.class, helper::getCurrentUser);
            assertEquals("Invalid authentication context", nullName.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
