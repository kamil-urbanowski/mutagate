package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.harsh.hospital.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class JwtServiceMutaGate3Test {

    @Test
    void extractUsernameReturnsSubjectOfValidlySignedToken() {
        String secret = "0123456789abcdef0123456789abcdef0123456789abcdef";
        JwtService service = new JwtService(new JwtProperties(secret, 3_600_000L));

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("alice")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3_600_000L))
                .signWith(key)
                .compact();

        assertEquals("alice", service.extractUsername(token));
    }
}
