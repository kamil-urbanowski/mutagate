package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate16Test {

    @Test
    void getMedications_returnsEmptyMutableSetByDefaultAndReflectsSetter() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, new User());

        Set<PatientMedication> initial = patient.getMedications();
        assertNotNull(initial);
        assertTrue(initial.isEmpty());

        // Returned set is the live internal set (same instance each call)
        assertSame(initial, patient.getMedications());

        PatientMedication med = new PatientMedication();
        initial.add(med);
        assertEquals(1, patient.getMedications().size());
        assertTrue(patient.getMedications().contains(med));

        // Setter replaces the set, and getter returns the exact new instance
        Set<PatientMedication> replacement = new HashSet<>();
        patient.setMedications(replacement);
        assertSame(replacement, patient.getMedications());
        assertTrue(patient.getMedications().isEmpty());

        // Null can be set and is returned as-is
        patient.setMedications(null);
        assertEquals(null, patient.getMedications());
    }
}
