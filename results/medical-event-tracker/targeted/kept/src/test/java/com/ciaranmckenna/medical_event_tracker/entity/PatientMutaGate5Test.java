package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate5Test {

    private static void setId(Patient patient, UUID id) throws Exception {
        Field field = Patient.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, id);
    }

    @Test
    void equals_returnsTrueForDistinctInstancesWithSameId_andFalseForDifferentId() throws Exception {
        UUID sharedId = UUID.randomUUID();

        Patient first = new Patient();
        Patient second = new Patient();
        Patient other = new Patient();

        setId(first, sharedId);
        setId(second, sharedId);
        setId(other, UUID.randomUUID());

        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertFalse(first.equals(other));
    }
}
