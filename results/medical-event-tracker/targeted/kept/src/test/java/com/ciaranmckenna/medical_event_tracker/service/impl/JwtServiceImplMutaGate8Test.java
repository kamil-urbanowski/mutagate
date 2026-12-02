package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate8Test {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = JwtServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void isTokenValidReturnsTrueForMatchingUsernameAndFalseForDifferentUsername() throws Exception {
        JwtServiceImpl service = new JwtServiceImpl();
        setField(service, "jwtSecret", "mySecretKey1234567890123456789012345678901234567890");
        setField(service, "jwtExpirationMs", 3600000L);
        setField(service, "refreshExpirationMs", 7200000L);

        User user = new User("alice", "alice@example.com", "password", "Alice", "Smith");
        user.setRole(User.Role.PRIMARY_USER);

        String token = service.generateToken(user);

        assertTrue(service.isTokenValid(token, "alice"));
        assertFalse(service.isTokenValid(token, "bob"));
    }
}
