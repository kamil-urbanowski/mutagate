package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMedicationMutaGate1Test {

    @Test
    void toStringIncludesAssociationsAndHandlesNulls() {
        Patient patient = new Patient();
        patient.setFirstName("Jane");
        patient.setLastName("Smith");

        Medication medication = new Medication();
        medication.setName("Aspirin");

        PatientMedication pm = new PatientMedication(patient, medication,
                new BigDecimal("2.500"), "mg",
                PatientMedication.Frequency.TWICE_DAILY, LocalDateTime.now().minusDays(1));

        String expectedFull = "PatientMedication{id=null, patient=" + patient.getFullName()
                + ", medication=Aspirin, dosage=2.500 mg, frequency=TWICE_DAILY, active=true}";
        assertEquals(expectedFull, pm.toString());

        pm.setActive(false);
        assertEquals("PatientMedication{id=null, patient=" + patient.getFullName()
                + ", medication=Aspirin, dosage=2.500 mg, frequency=TWICE_DAILY, active=false}",
                pm.toString());

        PatientMedication empty = new PatientMedication();
        assertEquals("PatientMedication{id=null, patient=null, medication=null, "
                + "dosage=null null, frequency=null, active=true}", empty.toString());
    }
}
