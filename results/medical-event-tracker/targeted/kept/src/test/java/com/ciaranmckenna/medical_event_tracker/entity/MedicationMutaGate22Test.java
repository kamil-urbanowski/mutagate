package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate22Test {

    @Test
    void getVersion_returnsUnderlyingVersionValue() throws Exception {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        // A new, unpersisted entity has no version; the mutant would return 0L instead.
        assertNull(medication.getVersion());

        Field versionField = Medication.class.getDeclaredField("version");
        versionField.setAccessible(true);
        versionField.set(medication, 7L);

        assertEquals(Long.valueOf(7L), medication.getVersion());
    }
}
