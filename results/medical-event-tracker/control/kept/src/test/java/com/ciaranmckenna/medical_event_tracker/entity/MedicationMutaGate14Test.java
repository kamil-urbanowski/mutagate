package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate14Test {

    @Test
    void isActive_reflectsDefaultsSettersAndSoftDelete() {
        Medication noArg = new Medication();
        assertTrue(noArg.isActive());

        Medication created = new Medication("Aspirin", Medication.MedicationType.TABLET);
        assertTrue(created.isActive());

        created.setActive(false);
        assertFalse(created.isActive());

        created.setActive(true);
        assertTrue(created.isActive());

        created.softDelete();
        assertFalse(created.isActive());

        // softDelete is idempotent
        created.softDelete();
        assertFalse(created.isActive());
    }
}
