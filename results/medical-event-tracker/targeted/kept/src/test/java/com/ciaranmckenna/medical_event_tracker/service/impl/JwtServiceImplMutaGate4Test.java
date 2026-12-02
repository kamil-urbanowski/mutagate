package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtServiceImplMutaGate4Test {

    @Test
    void extractUsernameReturnsSubjectOfGeneratedToken() {
        JwtServiceImpl service = new JwtServiceImpl();
        ReflectionTestUtils.setField(service, "jwtSecret",
                "mySecretKey1234567890123456789012345678901234567890");
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 604800000L);

        User user = new User("alice_user", "alice@example.com", "pw", "Alice", "Smith");
        user.setRole(User.Role.PRIMARY_USER);

        String token = service.generateToken(user);

        assertEquals("alice_user", service.extractUsername(token));
    }
}
