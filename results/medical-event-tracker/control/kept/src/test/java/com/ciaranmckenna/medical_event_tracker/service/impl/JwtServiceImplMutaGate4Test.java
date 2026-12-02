package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class JwtServiceImplMutaGate4Test {

    @Test
    void extractExpirationReflectsConfiguredExpirationInLocalTime() {
        JwtServiceImpl service = new JwtServiceImpl();
        ReflectionTestUtils.setField(service, "jwtSecret",
                "mySecretKey1234567890123456789012345678901234567890");
        long expirationMs = 3_600_000L;
        ReflectionTestUtils.setField(service, "jwtExpirationMs", expirationMs);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 7_200_000L);

        User user = new User("john", "john@example.com", "pw", "John", "Doe");
        user.setRole(User.Role.PRIMARY_USER);

        LocalDateTime before = LocalDateTime.now();
        String token = service.generateToken(user);
        LocalDateTime after = LocalDateTime.now();

        LocalDateTime expiration = service.extractExpiration(token);

        // JWT expiration has second precision, so allow a margin of 2 seconds.
        LocalDateTime lowerBound = before.plus(Duration.ofMillis(expirationMs)).minusSeconds(2);
        LocalDateTime upperBound = after.plus(Duration.ofMillis(expirationMs)).plusSeconds(2);

        assertTrue(!expiration.isBefore(lowerBound),
                "Expiration " + expiration + " should not be before " + lowerBound);
        assertTrue(!expiration.isAfter(upperBound),
                "Expiration " + expiration + " should not be after " + upperBound);

        // Refresh token should expire later than the access token.
        String refreshToken = service.generateRefreshToken(user);
        LocalDateTime refreshExpiration = service.extractExpiration(refreshToken);
        assertTrue(refreshExpiration.isAfter(expiration),
                "Refresh token expiration should be after access token expiration");
    }
}
