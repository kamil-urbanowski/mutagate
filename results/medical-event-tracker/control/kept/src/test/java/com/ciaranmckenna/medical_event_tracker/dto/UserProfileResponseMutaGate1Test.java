package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class UserProfileResponseMutaGate1Test {

    @Test
    void ofMapsEveryFieldFromUserToCorrespondingComponent() {
        UUID id = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        LocalDateTime updated = LocalDateTime.of(2024, 6, 7, 8, 9, 10);

        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        user.setId(id);
        user.setRole(User.Role.ADMIN);
        user.setEnabled(Boolean.FALSE);
        user.setCreatedAt(created);
        user.setUpdatedAt(updated);

        UserProfileResponse response = UserProfileResponse.of(user);

        assertEquals(id, response.id());
        assertEquals("jdoe", response.username());
        assertEquals("jdoe@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(User.Role.ADMIN, response.role());
        assertEquals(Boolean.FALSE, response.enabled());
        assertEquals(created, response.createdAt());
        assertEquals(updated, response.updatedAt());
        assertNotEquals(response.createdAt(), response.updatedAt());
    }
}
