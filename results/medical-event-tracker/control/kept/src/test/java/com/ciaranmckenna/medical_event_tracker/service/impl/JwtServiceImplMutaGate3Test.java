package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate3Test {

    @Test
    void generateRefreshToken_usesRefreshExpirationAndContainsOnlyRefreshClaims() {
        JwtServiceImpl service = new JwtServiceImpl();
        ReflectionTestUtils.setField(service, "jwtSecret",
                "mySecretKey1234567890123456789012345678901234567890");
        long accessExpirationMs = 1_000_000L;
        long refreshExpirationMs = 50_000_000L;
        ReflectionTestUtils.setField(service, "jwtExpirationMs", accessExpirationMs);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", refreshExpirationMs);

        User user = new User("refreshUser", "refresh@example.com", "pw", "First", "Last");
        user.setRole(User.Role.ADMIN);

        long before = System.currentTimeMillis();
        String token = service.generateRefreshToken(user);
        long after = System.currentTimeMillis();

        assertNotNull(token);
        Claims claims = service.extractAllClaims(token);

        assertEquals("refreshUser", claims.getSubject());
        assertEquals("refresh", claims.get("tokenType"));

        // user profile claims belong to access tokens only
        assertNull(claims.get("role"));
        assertNull(claims.get("email"));
        assertNull(claims.get("firstName"));
        assertNull(claims.get("lastName"));

        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();
        assertNotNull(issuedAt);
        assertNotNull(expiration);

        // JWT dates have second precision, so allow 1s tolerance either side
        assertTrue(issuedAt.getTime() >= before - 1000);
        assertTrue(issuedAt.getTime() <= after + 1000);

        long lifetime = expiration.getTime() - issuedAt.getTime();
        assertTrue(Math.abs(lifetime - refreshExpirationMs) <= 1000,
                "lifetime should match refresh expiration but was " + lifetime);
        assertFalse(Math.abs(lifetime - accessExpirationMs) <= 1000);

        assertTrue(service.isTokenValid(token, "refreshUser"));
        assertFalse(service.isTokenExpired(token));
    }
}
