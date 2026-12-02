package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class UserMutaGate11Test {

    @Test
    void getUpdatedAtReturnsValueSetBySetter() {
        User user = new User();
        assertNotNull(user.getUpdatedAt());

        LocalDateTime value = LocalDateTime.of(2024, 5, 17, 10, 30, 45);
        user.setUpdatedAt(value);

        assertSame(value, user.getUpdatedAt());
        assertEquals(value, user.getUpdatedAt());
    }
}
