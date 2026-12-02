package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate5Test {

    @Test
    void usersWithSameIdAreEqualAndShareHashCode() {
        UUID id = UUID.randomUUID();
        User first = new User();
        first.setId(id);
        User second = new User();
        second.setId(id);

        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());
    }
}
