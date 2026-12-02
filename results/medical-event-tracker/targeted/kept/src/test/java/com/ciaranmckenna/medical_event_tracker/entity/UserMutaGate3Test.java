package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate3Test {

    @Test
    void equalsComparesClassNullAndId() {
        UUID id = UUID.randomUUID();

        User first = new User();
        first.setId(id);
        User second = new User();
        second.setId(id);
        User different = new User();
        different.setId(UUID.randomUUID());

        // Distinct instances of the same class with the same id are equal
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());

        // Same class, different id
        assertFalse(first.equals(different));

        // Null is never equal
        assertFalse(first.equals(null));

        // Different class is never equal
        assertFalse(first.equals("not a user"));

        // Subclass with the same id has a different runtime class
        User subclass = new User() { };
        subclass.setId(id);
        assertFalse(first.equals(subclass));

        // Same instance
        assertTrue(first.equals(first));
    }
}
