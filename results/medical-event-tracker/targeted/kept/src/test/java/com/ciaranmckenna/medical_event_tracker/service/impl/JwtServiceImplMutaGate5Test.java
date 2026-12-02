package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate5Test {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = JwtServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void generateRefreshTokenProducesSignedTokenWithRefreshClaims() throws Exception {
        JwtServiceImpl service = new JwtServiceImpl();
        setField(service, "jwtSecret", "mySecretKey1234567890123456789012345678901234567890");
        setField(service, "jwtExpirationMs", 86400000L);
        setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("alice", "alice@example.com", "pw", "Alice", "Smith");

        String token = service.generateRefreshToken(user);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        Claims claims = service.extractAllClaims(token);
        assertEquals("refresh", claims.get("tokenType"));
        assertEquals("alice", claims.getSubject());
        assertNull(claims.get("role"));
        assertEquals("alice", service.extractUsername(token));
        assertTrue(service.isTokenValid(token, "alice"));
    }
}
