package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate24Test {

    @Test
    void getVersionReturnsTheStoredVersionValue() throws Exception {
        PatientMedication medication = new PatientMedication();

        assertNull(medication.getVersion());

        Field versionField = PatientMedication.class.getDeclaredField("version");
        versionField.setAccessible(true);
        versionField.set(medication, 42L);

        assertEquals(Long.valueOf(42L), medication.getVersion());
    }
}
