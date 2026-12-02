package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserMutaGate6Test {

    @Test
    void hashCodeDependsOnlyOnId() {
        UUID id = UUID.randomUUID();

        User first = new User("alpha", "alpha@example.com", "password1", "Alice", "Smith");
        first.setId(id);
        User second = new User("beta", "beta@example.com", "password2", "Bob", "Jones");
        second.setId(id);
        second.setRole(User.Role.ADMIN);
        second.setEnabled(false);

        // Same id, different other fields: same hash code
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(Objects.hash(id), first.hashCode());

        // Stable across repeated calls
        assertEquals(first.hashCode(), first.hashCode());

        // Null id hashes like Objects.hash((Object) null) == 31
        User noId = new User();
        assertEquals(Objects.hash((Object) null), noId.hashCode());
        assertEquals(31, noId.hashCode());

        // Changing the id changes the hash code
        UUID otherId = UUID.randomUUID();
        second.setId(otherId);
        assertEquals(Objects.hash(otherId), second.hashCode());
        assertNotEquals(first.hashCode(), second.hashCode());
    }
}
