package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageMutaGate3Test {

    @Test
    void getId_returnsTheIdThatWasSet() {
        MedicationDosage dosage = new MedicationDosage();
        assertNull(dosage.getId());

        UUID id = UUID.randomUUID();
        dosage.setId(id);

        assertNotNull(dosage.getId());
        assertSame(id, dosage.getId());
        assertEquals(id, dosage.getId());
    }
}
