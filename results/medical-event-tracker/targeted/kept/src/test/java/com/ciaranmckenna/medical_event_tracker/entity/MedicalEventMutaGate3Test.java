package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicalEventMutaGate3Test {

    @Test
    void getUpdatedAt_returnsValueSetBySetter() {
        MedicalEvent event = new MedicalEvent();
        assertNull(event.getUpdatedAt());

        LocalDateTime updatedAt = LocalDateTime.of(2024, 5, 17, 10, 30, 15);
        event.setUpdatedAt(updatedAt);

        assertEquals(updatedAt, event.getUpdatedAt());
    }
}
