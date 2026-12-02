package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate1Test {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = JwtServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void generatedTokenExpiresAfterIssuedAtByConfiguredDuration() throws Exception {
        JwtServiceImpl service = new JwtServiceImpl();
        setField(service, "jwtSecret", "mySecretKey1234567890123456789012345678901234567890");
        setField(service, "jwtExpirationMs", 3_600_000L);
        setField(service, "refreshExpirationMs", 7_200_000L);

        User user = new User("john", "john@example.com", "pw", "John", "Doe");
        user.setRole(User.Role.ADMIN);

        String token = service.generateToken(user);
        Claims claims = service.extractAllClaims(token);

        long diff = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertEquals(3_600_000L, diff);
        assertTrue(claims.getExpiration().getTime() > System.currentTimeMillis());
        assertTrue(service.isTokenValid(token, "john"));
    }
}
