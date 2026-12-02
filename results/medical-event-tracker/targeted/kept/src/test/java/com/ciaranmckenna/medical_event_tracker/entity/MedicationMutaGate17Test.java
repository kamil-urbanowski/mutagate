package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate17Test {

    @Test
    void getPatientMedications_returnsTheStoredSetWithItsContents() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        Set<PatientMedication> defaultSet = medication.getPatientMedications();
        assertTrue(defaultSet.isEmpty());

        PatientMedication patientMedication = new PatientMedication();
        Set<PatientMedication> assigned = new HashSet<>();
        assigned.add(patientMedication);
        medication.setPatientMedications(assigned);

        Set<PatientMedication> result = medication.getPatientMedications();
        assertSame(assigned, result);
        assertEquals(1, result.size());
        assertTrue(result.contains(patientMedication));
    }
}
