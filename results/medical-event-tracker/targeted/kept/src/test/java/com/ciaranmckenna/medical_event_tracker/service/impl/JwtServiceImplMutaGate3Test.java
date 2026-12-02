package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate3Test {

    @Test
    void extractExpirationReturnsNonNullTimeCloseToConfiguredExpiry() {
        JwtServiceImpl service = new JwtServiceImpl();
        long expirationMs = 3_600_000L;
        ReflectionTestUtils.setField(service, "jwtSecret",
                "mySecretKey1234567890123456789012345678901234567890");
        ReflectionTestUtils.setField(service, "jwtExpirationMs", expirationMs);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("john", "john@example.com", "pw", "John", "Doe");
        user.setRole(User.Role.PRIMARY_USER);

        LocalDateTime before = LocalDateTime.now();
        String token = service.generateToken(user);
        LocalDateTime expiration = service.extractExpiration(token);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(expiration);
        // JWT expiration is truncated to seconds, so allow a small tolerance
        LocalDateTime lower = before.plusNanos(expirationMs * 1_000_000L).minusSeconds(2);
        LocalDateTime upper = after.plusNanos(expirationMs * 1_000_000L).plusSeconds(2);
        assertTrue(expiration.isAfter(lower), "expiration too early: " + expiration);
        assertTrue(expiration.isBefore(upper), "expiration too late: " + expiration);
    }
}
