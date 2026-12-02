package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PatientMutaGate18Test {

    @Test
    void hashCode_isDerivedFromId_notConstantZero() {
        Patient patient = new Patient();

        // id is null for a new, unpersisted patient: Objects.hash((UUID) null) == 31
        int expected = Objects.hash((UUID) null);

        assertNotEquals(0, patient.hashCode());
        assertEquals(expected, patient.hashCode());
        assertEquals(31, patient.hashCode());
    }
}
