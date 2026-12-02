package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate36Test {

    @Test
    void toStringHandlesPresentAndNullPatient() {
        Patient patient = new Patient();
        patient.setFirstName("Jane");
        patient.setLastName("Doe");

        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        PatientMedication pm = new PatientMedication(patient, medication, new BigDecimal("2.500"),
                "mg", PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));

        String fullName = patient.getFullName();
        String withPatient = pm.toString();

        assertEquals("PatientMedication{id=null, patient=" + fullName
                + ", medication=Aspirin, dosage=2.500 mg, frequency=TWICE_DAILY, active=true}",
                withPatient);
        assertTrue(withPatient.contains("patient=" + fullName));
        assertFalse(withPatient.contains("patient=null"));

        pm.setPatient(null);
        String withoutPatient = pm.toString();

        assertEquals("PatientMedication{id=null, patient=null"
                + ", medication=Aspirin, dosage=2.500 mg, frequency=TWICE_DAILY, active=true}",
                withoutPatient);
    }
}
