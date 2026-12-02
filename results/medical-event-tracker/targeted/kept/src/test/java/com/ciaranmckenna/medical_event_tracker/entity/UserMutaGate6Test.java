package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate6Test {

    @Test
    void equalsReturnsFalseForNullAndDifferentClassButTrueForSameId() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);

        User sameId = new User();
        sameId.setId(id);

        assertFalse(user.equals(null));
        assertFalse(user.equals("not a user"));
        assertFalse(user.equals(id));
        assertTrue(user.equals(user));
        assertTrue(user.equals(sameId));
        assertEquals(user.hashCode(), sameId.hashCode());
    }
}
