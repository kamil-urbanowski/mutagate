package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.config.JwtProperties;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class JwtServiceMutaGate3Test {

    private static final String SECRET = "unit-test-secret-key-that-is-at-least-32-bytes-long!!";
    private static final String OTHER_SECRET = "another-different-secret-key-that-is-32-bytes-or-more!";

    @Test
    void extractUsernameReturnsSubjectForValidTokenAndRejectsInvalidOnes() {
        JwtService service = new JwtService(new JwtProperties(SECRET, 3_600_000L));
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        SecretKey otherKey = Keys.hmacShaKeyFor(OTHER_SECRET.getBytes(StandardCharsets.UTF_8));

        long now = System.currentTimeMillis();

        // Valid token: subject is returned
        String valid = Jwts.builder()
                .subject("alice")
                .issuedAt(new Date(now))
                .expiration(new Date(now + 600_000L))
                .signWith(key)
                .compact();
        assertEquals("alice", service.extractUsername(valid));

        // Token signed with a different key is rejected
        String wrongKey = Jwts.builder()
                .subject("alice")
                .expiration(new Date(now + 600_000L))
                .signWith(otherKey)
                .compact();
        assertThrows(JwtException.class, () -> service.extractUsername(wrongKey));

        // Expired token is rejected
        String expired = Jwts.builder()
                .subject("alice")
                .issuedAt(new Date(now - 120_000L))
                .expiration(new Date(now - 60_000L))
                .signWith(key)
                .compact();
        assertThrows(JwtException.class, () -> service.extractUsername(expired));

        // Unsigned token is rejected
        String unsigned = Jwts.builder()
                .subject("alice")
                .expiration(new Date(now + 600_000L))
                .compact();
        assertThrows(JwtException.class, () -> service.extractUsername(unsigned));

        // Malformed token is rejected
        assertThrows(JwtException.class, () -> service.extractUsername("not-a-jwt"));
    }
}
