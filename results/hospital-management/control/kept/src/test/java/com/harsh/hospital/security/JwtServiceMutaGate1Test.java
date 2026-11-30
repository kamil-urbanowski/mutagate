package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.harsh.hospital.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.springframework.cglib.proxy.Callback;
import org.springframework.cglib.proxy.Enhancer;
import org.springframework.cglib.proxy.Factory;
import org.springframework.cglib.proxy.MethodInterceptor;
import org.springframework.cglib.proxy.MethodProxy;
import org.springframework.objenesis.ObjenesisStd;

class JwtServiceMutaGate1Test {

    private static final String SECRET = "unit-test-secret-key-which-is-at-least-32-bytes-long!";
    private static final long EXPIRATION_MS = 3_600_000L;

    private static AppUserDetails stubUser(String username, Long userId, Object roleValue) {
        MethodInterceptor interceptor = new MethodInterceptor() {
            @Override
            public Object intercept(Object obj, Method method, Object[] args, MethodProxy proxy) {
                switch (method.getName()) {
                    case "getUsername":
                        return username;
                    case "getUserId":
                        return userId;
                    case "getRole":
                        return roleValue;
                    default:
                        return null;
                }
            }
        };
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(AppUserDetails.class);
        enhancer.setCallbackType(MethodInterceptor.class);
        Class<?> proxyClass = enhancer.createClass();
        Object instance = new ObjenesisStd().newInstance(proxyClass);
        ((Factory) instance).setCallbacks(new Callback[] {interceptor});
        return (AppUserDetails) instance;
    }

    @Test
    void generateTokenEmbedsSubjectRoleUidAndExpiryWithHmacSignature() throws Exception {
        JwtService service = new JwtService(new JwtProperties(SECRET, EXPIRATION_MS));

        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object[] roles = roleType.getEnumConstants();
        Object role = roles[roles.length - 1];
        String expectedRoleName = ((Enum<?>) role).name();

        AppUserDetails user = stubUser("dr.smith", 42L, role);

        String token = service.generateToken(user);
        assertNotNull(token);

        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Jws<Claims> jws = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        Claims claims = jws.getPayload();

        // jjwt selects the HMAC strength from the key length; this 52-byte secret yields HS384
        assertEquals("HS384", jws.getHeader().getAlgorithm());
        assertEquals("dr.smith", claims.getSubject());
        assertEquals(expectedRoleName, claims.get("role", String.class));
        assertEquals(42L, claims.get("uid", Number.class).longValue());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertEquals(
                EXPIRATION_MS,
                claims.getExpiration().getTime() - claims.getIssuedAt().getTime());
        assertEquals("dr.smith", service.extractUsername(token));
    }
}
