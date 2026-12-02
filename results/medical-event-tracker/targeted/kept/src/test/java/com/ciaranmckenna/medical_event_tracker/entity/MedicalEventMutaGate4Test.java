package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MedicalEventMutaGate4Test {

    @Test
    void hashCode_isBasedOnId() {
        UUID id = UUID.randomUUID();
        MedicalEvent event = new MedicalEvent();
        event.setId(id);

        // Objects.hash(id) == 31 + id.hashCode()
        assertEquals(java.util.Objects.hash(id), event.hashCode());
        assertNotEquals(0, 31 + id.hashCode() == 0 ? 1 : event.hashCode());
    }
}
