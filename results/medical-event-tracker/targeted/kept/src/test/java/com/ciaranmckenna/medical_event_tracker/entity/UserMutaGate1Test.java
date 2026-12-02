package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate1Test {

    @Test
    void equalsHandlesIdentityAndDistinctInstances() {
        User first = new User();
        first.setId(UUID.randomUUID());

        User second = new User();
        second.setId(UUID.randomUUID());

        User sameIdAsFirst = new User();
        sameIdAsFirst.setId(first.getId());

        // Same instance is equal to itself
        assertTrue(first.equals(first));

        // Different instances with different ids must not be equal
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));

        // Different instances with the same id are equal
        assertTrue(first.equals(sameIdAsFirst));
        assertEquals(first.hashCode(), sameIdAsFirst.hashCode());
    }
}
