package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMutaGate4Test {

    @Test
    void equalsReturnsTrueForSameInstance() {
        User user = new User("someuser", "some@example.com", "password123", "John", "Doe");

        assertTrue(user.equals(user));
    }
}
