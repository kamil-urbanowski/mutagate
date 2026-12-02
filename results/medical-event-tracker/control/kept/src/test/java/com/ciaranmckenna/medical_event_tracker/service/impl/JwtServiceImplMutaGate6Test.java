package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceImplMutaGate6Test {

    @Test
    void extractUsernameReturnsSubjectForAccessAndRefreshTokensAndRejectsTamperedOrForeignKeyTokens() {
        JwtServiceImpl service = new JwtServiceImpl();
        ReflectionTestUtils.setField(service, "jwtSecret", "mySecretKey1234567890123456789012345678901234567890");
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("alice", "alice@example.com", "pw", "Alice", "Smith");
        user.setRole(User.Role.ADMIN);

        String accessToken = service.generateToken(user);
        String refreshToken = service.generateRefreshToken(user);

        assertEquals("alice", service.extractUsername(accessToken));
        assertEquals("alice", service.extractUsername(refreshToken));

        User other = new User("bob", "bob@example.com", "pw", "Bob", "Jones");
        other.setRole(User.Role.PRIMARY_USER);
        String otherToken = service.generateToken(other);
        assertEquals("bob", service.extractUsername(otherToken));
        assertNotEquals(service.extractUsername(accessToken), service.extractUsername(otherToken));

        // A token signed with a different key must be rejected
        JwtServiceImpl foreign = new JwtServiceImpl();
        ReflectionTestUtils.setField(foreign, "jwtSecret", "aDifferentSecretKey12345678901234567890123456789012345");
        ReflectionTestUtils.setField(foreign, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(foreign, "refreshExpirationMs", 604800000L);
        String foreignToken = foreign.generateToken(user);
        assertThrows(JwtException.class, () -> service.extractUsername(foreignToken));

        // A tampered payload must be rejected
        String[] parts = accessToken.split("\\.");
        String tampered = parts[0] + "." + otherToken.split("\\.")[1] + "." + parts[2];
        assertThrows(JwtException.class, () -> service.extractUsername(tampered));
    }
}
