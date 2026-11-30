package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class JwtServiceMutaGate2Test {

    @Test
    void constructorDerivesKeyFromSecretAndStoresExpiration() throws Exception {
        String secret = "0123456789-0123456789-0123456789-0123456789";
        String otherSecret = "abcdefghij-abcdefghij-abcdefghij-abcdefghij";
        long expirationMs = 60_000L;

        AppUserDetails user = mock(AppUserDetails.class);
        when(user.getUsername()).thenReturn("alice");
        when(user.getUserId()).thenReturn(7L);
        Object role = AppUserDetails.class.getMethod("getRole").getReturnType().getEnumConstants()[0];
        doReturn(role).when(user).getRole();

        JwtService service = new JwtService(new JwtProperties(secret, expirationMs));
        String token = service.generateToken(user);

        SecretKey expectedKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser().verifyWith(expectedKey).build()
                .parseSignedClaims(token).getPayload();

        assertEquals("alice", claims.getSubject());
        assertEquals(expirationMs,
                claims.getExpiration().getTime() - claims.getIssuedAt().getTime());
        assertEquals("alice", service.extractUsername(token));

        JwtService otherService = new JwtService(new JwtProperties(otherSecret, expirationMs));
        assertThrows(JwtException.class, () -> otherService.extractUsername(token));
    }
}
