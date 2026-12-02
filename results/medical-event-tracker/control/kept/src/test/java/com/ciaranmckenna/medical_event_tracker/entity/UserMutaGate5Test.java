package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class UserMutaGate5Test {

    @Test
    void onUpdate_refreshesUpdatedAtToCurrentTimeAndLeavesCreatedAtUnchanged() {
        User user = new User("medicaluser", "medicaluser@example.com", "Password123!", "John", "Doe");

        LocalDateTime oldCreatedAt = LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime oldUpdatedAt = LocalDateTime.of(2001, 2, 3, 4, 5);
        user.setCreatedAt(oldCreatedAt);
        user.setUpdatedAt(oldUpdatedAt);

        LocalDateTime before = LocalDateTime.now();
        user.onUpdate();
        LocalDateTime after = LocalDateTime.now();

        LocalDateTime updatedAt = user.getUpdatedAt();
        assertFalse(updatedAt.isEqual(oldUpdatedAt), "updatedAt should have changed");
        assertFalse(updatedAt.isBefore(before), "updatedAt should not be before the call started");
        assertFalse(updatedAt.isAfter(after), "updatedAt should not be after the call finished");
        assertEquals(oldCreatedAt, user.getCreatedAt(), "createdAt must not be modified by onUpdate");
    }
}
