package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate3Test {

    private static class SubUser extends User {
    }

    @Test
    void equals_isBasedOnIdOnlyAndHandlesNullsAndSubclasses() {
        UUID id = UUID.randomUUID();

        User a = new User("alice", "alice@example.com", "password1", "Alice", "One");
        User b = new User("bob", "bob@example.com", "password2", "Bob", "Two");
        a.setId(id);
        b.setId(id);

        // same id, all other fields differ -> equal, and hash codes match
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // different ids -> not equal even if other fields are identical
        User c = new User("alice", "alice@example.com", "password1", "Alice", "One");
        c.setId(UUID.randomUUID());
        assertFalse(a.equals(c));

        // null id on one side only -> not equal, both directions
        User noId = new User("alice", "alice@example.com", "password1", "Alice", "One");
        assertFalse(a.equals(noId));
        assertFalse(noId.equals(a));

        // two users with null ids are equal (Objects.equals(null, null))
        User noId2 = new User("other", "other@example.com", "password3", "Other", "Person");
        assertTrue(noId.equals(noId2));

        // null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a user"));

        // subclass with same id is not equal because getClass() differs
        SubUser sub = new SubUser();
        sub.setId(id);
        assertFalse(a.equals(sub));
        assertFalse(sub.equals(a));
    }
}
