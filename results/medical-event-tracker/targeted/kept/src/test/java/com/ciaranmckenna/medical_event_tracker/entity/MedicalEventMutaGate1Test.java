package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicalEventMutaGate1Test {

    @Test
    void equals_returnsFalseForNullAndDifferentClass() {
        UUID id = UUID.randomUUID();
        MedicalEvent event = new MedicalEvent();
        event.setId(id);

        assertFalse(event.equals(null));
        assertFalse(event.equals(id));
        assertFalse(event.equals("not a medical event"));

        MedicalEvent sameId = new MedicalEvent();
        sameId.setId(id);
        assertTrue(event.equals(sameId));
        assertEquals(event.hashCode(), sameId.hashCode());
    }
}
