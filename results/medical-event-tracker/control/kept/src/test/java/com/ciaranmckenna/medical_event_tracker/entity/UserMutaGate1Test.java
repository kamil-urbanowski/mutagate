package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate1Test {

    @Test
    void toStringContainsAllFieldsInExpectedFormatAndExcludesPassword() {
        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        LocalDateTime created = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        LocalDateTime updated = LocalDateTime.of(2025, 6, 7, 8, 9, 10);

        User user = new User("johnny", "john@example.com", "SecretPass123", "John", "Doe");
        user.setId(id);
        user.setRole(User.Role.ADMIN);
        user.setEnabled(false);
        user.setCreatedAt(created);
        user.setUpdatedAt(updated);

        String expected = "User{"
                + "id=" + id
                + ", username='johnny'"
                + ", email='john@example.com'"
                + ", firstName='John'"
                + ", lastName='Doe'"
                + ", role=ADMIN"
                + ", enabled=false"
                + ", createdAt=" + created
                + ", updatedAt=" + updated
                + "}";

        assertEquals(expected, user.toString());
        assertFalse(user.toString().contains("SecretPass123"));
    }
}
