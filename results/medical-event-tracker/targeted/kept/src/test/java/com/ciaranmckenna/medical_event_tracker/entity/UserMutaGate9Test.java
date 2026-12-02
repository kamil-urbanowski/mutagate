package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserMutaGate9Test {

    @Test
    void getFirstName_returnsValueSetViaConstructorAndSetter() {
        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        assertEquals("John", user.getFirstName());

        user.setFirstName("Jane");
        assertEquals("Jane", user.getFirstName());
    }
}
