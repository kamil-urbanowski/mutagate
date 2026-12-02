package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceImplMutaGate7Test {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = JwtServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void isTokenExpired_returnsFalseForFreshTokensAndRejectsAlreadyExpiredToken() throws Exception {
        JwtServiceImpl service = new JwtServiceImpl();
        setField(service, "jwtSecret", "testSecretKey12345678901234567890123456789012345");
        setField(service, "jwtExpirationMs", 3_600_000L);
        setField(service, "refreshExpirationMs", 7_200_000L);

        User user = new User("jdoe", "jdoe@example.com", "pw", "John", "Doe");
        user.setRole(User.Role.ADMIN);

        String accessToken = service.generateToken(user);
        String refreshToken = service.generateRefreshToken(user);

        assertFalse(service.isTokenExpired(accessToken));
        assertFalse(service.isTokenExpired(refreshToken));

        JwtServiceImpl expiredService = new JwtServiceImpl();
        setField(expiredService, "jwtSecret", "testSecretKey12345678901234567890123456789012345");
        setField(expiredService, "jwtExpirationMs", -60_000L);
        setField(expiredService, "refreshExpirationMs", -60_000L);

        String expiredToken = expiredService.generateToken(user);

        assertThrows(ExpiredJwtException.class, () -> expiredService.isTokenExpired(expiredToken));
    }
}
