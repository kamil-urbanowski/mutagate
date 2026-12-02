package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMutaGate8Test {

    @Test
    void setId_updatesIdAndAffectsEqualityHashCodeAndToString() {
        User user = new User("someuser", "some@example.com", "password123", "First", "Last");
        assertNull(user.getId());

        UUID id = UUID.randomUUID();
        user.setId(id);
        assertSame(id, user.getId());

        User other = new User("otheruser", "other@example.com", "password456", "Other", "Person");
        other.setId(UUID.fromString(id.toString()));

        // Equality and hashCode are based solely on id
        assertEquals(user, other);
        assertEquals(user.hashCode(), other.hashCode());
        assertTrue(user.toString().contains("id=" + id));

        // Changing the id breaks equality
        UUID newId = UUID.randomUUID();
        other.setId(newId);
        assertEquals(newId, other.getId());
        assertNotEquals(user, other);
        assertTrue(other.toString().contains("id=" + newId));

        // Setting null clears the id
        user.setId(null);
        assertNull(user.getId());
        assertTrue(user.toString().contains("id=null"));
    }
}
