package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate5Test {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = JwtServiceImpl.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void isTokenValidChecksUsernameMatchAndExpiry() throws Exception {
        JwtServiceImpl service = new JwtServiceImpl();
        setField(service, "jwtSecret", "mySecretKey1234567890123456789012345678901234567890");
        setField(service, "jwtExpirationMs", 3_600_000L);
        setField(service, "refreshExpirationMs", 7_200_000L);

        User user = new User("alice", "alice@example.com", "pw", "Alice", "Smith");
        user.setRole(User.Role.PRIMARY_USER);

        String token = service.generateToken(user);

        // matching username, unexpired token
        assertTrue(service.isTokenValid(token, "alice"));

        // mismatched usernames (including case difference)
        assertFalse(service.isTokenValid(token, "bob"));
        assertFalse(service.isTokenValid(token, "Alice"));
        assertFalse(service.isTokenValid(token, ""));

        // refresh token for same user is also valid for that username
        String refresh = service.generateRefreshToken(user);
        assertTrue(service.isTokenValid(refresh, "alice"));

        // expired token: parser rejects it, so validation throws
        setField(service, "jwtExpirationMs", -60_000L);
        String expired = service.generateToken(user);
        assertThrows(ExpiredJwtException.class, () -> service.isTokenValid(expired, "alice"));
    }
}
