package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMedicationMutaGate16Test {

    @Test
    void getIdReturnsAssignedId() throws Exception {
        PatientMedication patientMedication = new PatientMedication();
        assertNull(patientMedication.getId());

        UUID expected = UUID.randomUUID();
        Field idField = PatientMedication.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(patientMedication, expected);

        assertEquals(expected, patientMedication.getId());
    }
}
