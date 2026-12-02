package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class JwtServiceImplMutaGate2Test {

    @Test
    void extractAllClaimsReturnsParsedClaims() {
        JwtServiceImpl service = new JwtServiceImpl();
        ReflectionTestUtils.setField(service, "jwtSecret",
                "mySecretKey1234567890123456789012345678901234567890");
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("alice", "alice@example.com", "pw", "Alice", "Smith");
        user.setRole(User.Role.ADMIN);

        String token = service.generateToken(user);
        Claims claims = service.extractAllClaims(token);

        assertNotNull(claims);
        assertEquals("alice", claims.getSubject());
        assertEquals("alice@example.com", claims.get("email", String.class));
        assertEquals("ADMIN", claims.get("role", String.class));
    }
}
