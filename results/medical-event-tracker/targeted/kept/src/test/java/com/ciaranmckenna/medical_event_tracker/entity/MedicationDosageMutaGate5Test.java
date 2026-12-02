package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MedicationDosageMutaGate5Test {

    @Test
    void hashCode_isDerivedFromId() {
        MedicationDosage noId = new MedicationDosage();
        // Objects.hash((Object) null) with a single null element is 31 * 1 + 0
        assertEquals(31, noId.hashCode());

        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(id);

        assertEquals(Objects.hash(id), dosage.hashCode());
        assertNotEquals(0, dosage.hashCode());
    }
}
