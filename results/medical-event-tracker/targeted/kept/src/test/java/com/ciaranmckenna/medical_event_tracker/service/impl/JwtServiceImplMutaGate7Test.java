package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;

class JwtServiceImplMutaGate7Test {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = JwtServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void freshTokenIsNotExpired() throws Exception {
        JwtServiceImpl service = new JwtServiceImpl();
        setField(service, "jwtSecret", "mySecretKey1234567890123456789012345678901234567890");
        setField(service, "jwtExpirationMs", 3_600_000L);
        setField(service, "refreshExpirationMs", 7_200_000L);

        User user = new User("alice", "alice@example.com", "password", "Alice", "Smith");
        user.setRole(User.Role.PRIMARY_USER);

        String token = service.generateToken(user);

        assertFalse(service.isTokenExpired(token));
    }
}
