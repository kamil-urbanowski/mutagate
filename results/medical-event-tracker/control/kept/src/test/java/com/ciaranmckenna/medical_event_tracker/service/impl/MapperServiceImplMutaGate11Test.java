package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate11Test {

    @Test
    void mapToUserProfileResponseCopiesAllUserFields() {
        MapperServiceImpl mapper = new MapperServiceImpl(null);

        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 6, 7, 8, 9, 10);

        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        user.setId(id);
        user.setRole(User.Role.ADMIN);
        user.setEnabled(Boolean.FALSE);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);

        UserProfileResponse response = mapper.mapToUserProfileResponse(user);

        assertEquals(id, response.id());
        assertEquals("jdoe", response.username());
        assertEquals("jdoe@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(User.Role.ADMIN, response.role());
        assertEquals(Boolean.FALSE, response.enabled());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }
}
