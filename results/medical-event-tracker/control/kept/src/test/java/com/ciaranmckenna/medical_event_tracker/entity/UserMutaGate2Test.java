package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMutaGate2Test {

    @Test
    void constructorSetsFieldsAndKeepsDefaultsFromNoArgConstructor() {
        LocalDateTime before = LocalDateTime.now();

        User user = new User("alice", "alice@example.com", "secret123", "Alice", "Smith");

        LocalDateTime after = LocalDateTime.now();

        assertEquals("alice", user.getUsername());
        assertEquals("alice@example.com", user.getEmail());
        assertEquals("secret123", user.getPassword());
        assertEquals("Alice", user.getFirstName());
        assertEquals("Smith", user.getLastName());

        assertNull(user.getId());
        assertEquals(User.Role.PRIMARY_USER, user.getRole());
        assertEquals(Boolean.TRUE, user.getEnabled());

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        assertFalse(user.getCreatedAt().isBefore(before));
        assertFalse(user.getCreatedAt().isAfter(after));
        assertFalse(user.getUpdatedAt().isBefore(before));
        assertFalse(user.getUpdatedAt().isAfter(after));
        assertTrue(!user.getUpdatedAt().isBefore(user.getCreatedAt()));
    }
}
