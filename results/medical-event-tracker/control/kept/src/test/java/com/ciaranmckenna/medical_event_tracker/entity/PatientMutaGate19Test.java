package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMutaGate19Test {

    @Test
    void getVersion_returnsNullWhenNew_andReflectsVersionFieldValue() throws Exception {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, new User());

        // Not persisted yet, so no version has been assigned
        assertNull(patient.getVersion());

        Field versionField = Patient.class.getDeclaredField("version");
        versionField.setAccessible(true);

        versionField.set(patient, 7L);
        assertEquals(Long.valueOf(7L), patient.getVersion());

        versionField.set(patient, 42L);
        assertEquals(Long.valueOf(42L), patient.getVersion());

        versionField.set(patient, null);
        assertNull(patient.getVersion());
    }
}
