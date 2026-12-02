package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserMutaGate12Test {

    @Test
    void setEmail_overwritesPreviousValueAndAcceptsNull_withoutAffectingOtherFields() {
        User user = new User("medicaluser", "old@example.com", "password123", "John", "Doe");

        user.setEmail("new@example.com");
        assertEquals("new@example.com", user.getEmail());
        assertEquals("medicaluser", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());

        user.setEmail(null);
        assertNull(user.getEmail());
        assertEquals("medicaluser", user.getUsername());
    }
}
