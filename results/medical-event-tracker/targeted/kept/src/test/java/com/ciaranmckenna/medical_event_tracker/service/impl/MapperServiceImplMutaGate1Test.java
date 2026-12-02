package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate1Test {

    @Test
    void mapToAuthResponseReturnsResponseBuiltFromUserTokenAndExpiry() {
        MapperServiceImpl mapper = new MapperServiceImpl(new InputSanitizer());

        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        UUID id = UUID.randomUUID();
        user.setId(id);

        LocalDateTime expiresAt = LocalDateTime.of(2030, 1, 2, 3, 4, 5);

        AuthResponse response = mapper.mapToAuthResponse(user, "token-123", expiresAt);

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("jdoe", response.username());
        assertEquals("jdoe@example.com", response.email());
        assertEquals("token-123", response.token());
        assertEquals(expiresAt, response.expiresAt());
    }
}
