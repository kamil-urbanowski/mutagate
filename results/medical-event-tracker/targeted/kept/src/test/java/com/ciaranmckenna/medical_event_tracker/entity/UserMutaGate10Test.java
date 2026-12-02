package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UserMutaGate10Test {

    @Test
    void getLastName_returnsValueSetViaConstructorAndSetter() {
        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        assertEquals("Doe", user.getLastName());

        user.setLastName("Smith");
        assertEquals("Smith", user.getLastName());
    }
}
