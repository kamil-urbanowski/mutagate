package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMutaGate4Test {

    @Test
    void defaultConstructorInitialisesTimestampsAndDefaults() {
        LocalDateTime before = LocalDateTime.now();
        User user = new User();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());

        assertFalse(user.getCreatedAt().isBefore(before));
        assertFalse(user.getCreatedAt().isAfter(after));
        assertFalse(user.getUpdatedAt().isBefore(before));
        assertFalse(user.getUpdatedAt().isAfter(after));

        // The two timestamps are taken back to back, so they must be very close
        // and updatedAt must not precede createdAt.
        assertFalse(user.getUpdatedAt().isBefore(user.getCreatedAt()));
        assertTrue(Duration.between(user.getCreatedAt(), user.getUpdatedAt()).toMillis() < 1000);

        assertNull(user.getId());
        assertNull(user.getUsername());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertNull(user.getFirstName());
        assertNull(user.getLastName());
        assertEquals(User.Role.PRIMARY_USER, user.getRole());
        assertEquals(Boolean.TRUE, user.getEnabled());
    }
}
