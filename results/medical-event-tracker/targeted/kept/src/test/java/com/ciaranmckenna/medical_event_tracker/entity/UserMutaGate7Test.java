package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate7Test {

    @Test
    void equalsComparesIds() {
        User a = new User("alice", "a@example.com", "password1", "Alice", "Smith");
        User b = new User("bob", "b@example.com", "password2", "Bob", "Jones");
        a.setId(UUID.randomUUID());
        b.setId(UUID.randomUUID());

        assertNotEquals(a, b);

        UUID shared = UUID.randomUUID();
        a.setId(shared);
        b.setId(shared);
        assertEquals(a, b);
    }
}
