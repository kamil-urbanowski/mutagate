package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class UserMutaGate10Test {

    @Test
    void setUsername_overwritesValueAndAllowsNullWithoutAffectingOtherFields() {
        User user = new User("original", "orig@example.com", "password123", "John", "Doe");

        user.setUsername("newname");
        assertEquals("newname", user.getUsername());

        String replacement = "another";
        user.setUsername(replacement);
        assertSame(replacement, user.getUsername());

        user.setUsername(null);
        assertNull(user.getUsername());

        assertEquals("orig@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals(User.Role.PRIMARY_USER, user.getRole());
    }
}
