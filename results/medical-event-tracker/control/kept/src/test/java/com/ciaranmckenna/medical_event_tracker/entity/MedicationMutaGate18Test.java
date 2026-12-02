package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate18Test {

    @Test
    void getVersion_returnsNullForNewEntityAndReflectsStoredValue() throws Exception {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        // A freshly created, unpersisted entity has no version
        assertNull(medication.getVersion());

        Field versionField = Medication.class.getDeclaredField("version");
        versionField.setAccessible(true);

        versionField.set(medication, 7L);
        assertEquals(Long.valueOf(7L), medication.getVersion());

        versionField.set(medication, 0L);
        assertEquals(Long.valueOf(0L), medication.getVersion());

        versionField.set(medication, null);
        assertNull(medication.getVersion());
    }
}
