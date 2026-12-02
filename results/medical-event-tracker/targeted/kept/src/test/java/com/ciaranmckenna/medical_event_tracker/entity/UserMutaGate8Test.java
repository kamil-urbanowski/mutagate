package com.ciaranmckenna.medical_event_tracker.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class UserMutaGate8Test {

    @Test
    void getCreatedAt_returnsValueSetAndDefaultIsNotNull() {
        User user = new User();
        assertNotNull(user.getCreatedAt());

        LocalDateTime expected = LocalDateTime.of(2024, 5, 17, 10, 30, 15);
        user.setCreatedAt(expected);

        assertEquals(expected, user.getCreatedAt());
    }
}
