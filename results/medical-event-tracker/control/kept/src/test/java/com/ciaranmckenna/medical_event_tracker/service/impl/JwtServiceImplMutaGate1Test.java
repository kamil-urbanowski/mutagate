package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate1Test {

    @Test
    void generateTokenContainsUserClaimsSubjectAndExpiration() {
        JwtServiceImpl service = new JwtServiceImpl();
        ReflectionTestUtils.setField(service, "jwtSecret",
                "mySecretKey1234567890123456789012345678901234567890");
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 3600000L);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("jdoe", "jdoe@example.com", "pw", "John", "Doe");
        user.setRole(User.Role.ADMIN);

        long before = System.currentTimeMillis();
        String token = service.generateToken(user);
        long after = System.currentTimeMillis();

        assertNotNull(token);
        Claims claims = service.extractAllClaims(token);

        assertEquals("jdoe", claims.getSubject());
        assertEquals("ADMIN", claims.get("role", String.class));
        assertEquals("jdoe@example.com", claims.get("email", String.class));
        assertEquals("John", claims.get("firstName", String.class));
        assertEquals("Doe", claims.get("lastName", String.class));
        assertNull(claims.get("tokenType"));

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        long lifetime = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        // JWT dates are truncated to seconds, so allow a 1s tolerance
        assertTrue(Math.abs(lifetime - 3600000L) <= 1000L, "lifetime was " + lifetime);
        assertTrue(claims.getIssuedAt().getTime() >= before - 1000L);
        assertTrue(claims.getIssuedAt().getTime() <= after + 1000L);

        assertEquals("jdoe", service.extractUsername(token));
        assertTrue(service.isTokenValid(token, "jdoe"));
    }
}
