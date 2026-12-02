package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MedicationDosageMutaGate1Test {

    @Test
    void equals_returnsFalseForNullAndDifferentTypeAndDifferentId() {
        UUID id = UUID.randomUUID();
        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(id);

        assertFalse(dosage.equals(null));
        assertFalse(dosage.equals("not a dosage"));

        MedicationDosage other = new MedicationDosage();
        other.setId(UUID.randomUUID());
        assertNotEquals(dosage, other);
    }
}
