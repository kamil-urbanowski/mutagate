package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate14Test {

    @Test
    void getIdReturnsAssignedId() throws Exception {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertNull(medication.getId());

        UUID expected = UUID.randomUUID();
        Field idField = Medication.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(medication, expected);

        assertEquals(expected, medication.getId());
    }
}
