package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceImplMutaGate2Test {

    @Test
    void extractAllClaimsReturnsClaimsForValidTokenAndRejectsTamperedOrForeignOrExpiredTokens() {
        JwtServiceImpl service = new JwtServiceImpl();
        String secret = "mySecretKey1234567890123456789012345678901234567890";
        ReflectionTestUtils.setField(service, "jwtSecret", secret);
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("alice", "alice@example.com", "pw", "Alice", "Smith");
        user.setRole(User.Role.ADMIN);

        String token = service.generateToken(user);
        Claims claims = service.extractAllClaims(token);

        assertNotNull(claims);
        assertEquals("alice", claims.getSubject());
        assertEquals("ADMIN", claims.get("role", String.class));
        assertEquals("alice@example.com", claims.get("email", String.class));
        assertEquals("Alice", claims.get("firstName", String.class));
        assertEquals("Smith", claims.get("lastName", String.class));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));

        // Refresh token carries its own claim
        Claims refreshClaims = service.extractAllClaims(service.generateRefreshToken(user));
        assertEquals("refresh", refreshClaims.get("tokenType", String.class));
        assertEquals("alice", refreshClaims.getSubject());

        // Token signed with a different key must be rejected
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "anotherDifferentSecretKey12345678901234567890123456".getBytes(StandardCharsets.UTF_8));
        String foreignToken = Jwts.builder()
                .subject("alice")
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(otherKey)
                .compact();
        assertThrows(JwtException.class, () -> service.extractAllClaims(foreignToken));

        // Tampered payload must be rejected
        String[] parts = token.split("\\.");
        String tampered = parts[0] + "." + parts[1] + "A." + parts[2];
        assertThrows(JwtException.class, () -> service.extractAllClaims(tampered));

        // Expired token signed with the correct key must be rejected
        SecretKey rightKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        String expiredToken = Jwts.builder()
                .subject("alice")
                .issuedAt(new Date(System.currentTimeMillis() - 120000))
                .expiration(new Date(System.currentTimeMillis() - 60000))
                .signWith(rightKey)
                .compact();
        assertThrows(JwtException.class, () -> service.extractAllClaims(expiredToken));

        // Unsigned token must be rejected
        String unsigned = Jwts.builder()
                .subject("alice")
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .compact();
        assertThrows(JwtException.class, () -> service.extractAllClaims(unsigned));
    }
}
