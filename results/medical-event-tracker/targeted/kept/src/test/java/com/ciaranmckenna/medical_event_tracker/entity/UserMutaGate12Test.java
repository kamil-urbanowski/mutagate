package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate12Test {

    @Test
    void hashCodeIsDerivedFromId() {
        UUID id = new UUID(1L, 2L);

        User first = new User();
        first.setId(id);
        User second = new User();
        second.setId(new UUID(1L, 2L));

        int expected = 31 + id.hashCode();

        assertNotEquals(0, expected);
        assertEquals(expected, first.hashCode());
        assertEquals(first.hashCode(), second.hashCode());
    }
}
