package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate10Test {

    @Test
    void mapToAuthResponseCopiesUserFieldsTokenAndExpiry() {
        MapperServiceImpl mapper = new MapperServiceImpl(null);

        UUID id = UUID.randomUUID();
        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        user.setId(id);
        user.setRole(User.Role.ADMIN);

        LocalDateTime expiresAt = LocalDateTime.of(2030, 5, 17, 10, 30, 15);
        String token = "token-abc-123";

        AuthResponse response = mapper.mapToAuthResponse(user, token, expiresAt);

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("jdoe", response.username());
        assertEquals("jdoe@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(User.Role.ADMIN, response.role());
        assertEquals(token, response.token());
        assertEquals(expiresAt, response.expiresAt());
    }
}
