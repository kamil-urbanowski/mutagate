package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate15Test {

    @Test
    void getPatientMedications_isEmptyByDefault_andReturnsSameLiveSetAndAssignedSet() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        Set<PatientMedication> initial = medication.getPatientMedications();
        assertNotNull(initial);
        assertTrue(initial.isEmpty());

        // Same instance returned on repeated calls (live reference, not a copy)
        assertSame(initial, medication.getPatientMedications());

        // Mutating the returned set is reflected in subsequent calls
        PatientMedication pm = new PatientMedication();
        initial.add(pm);
        assertEquals(1, medication.getPatientMedications().size());
        assertTrue(medication.getPatientMedications().contains(pm));

        // Default constructor also initialises a non-null empty set
        Medication other = new Medication();
        assertNotNull(other.getPatientMedications());
        assertTrue(other.getPatientMedications().isEmpty());

        // Assigned set is returned as-is
        Set<PatientMedication> replacement = new HashSet<>();
        medication.setPatientMedications(replacement);
        assertSame(replacement, medication.getPatientMedications());
        assertTrue(medication.getPatientMedications().isEmpty());

        // Null assignment is returned as null
        medication.setPatientMedications(null);
        assertEquals(null, medication.getPatientMedications());
    }
}
