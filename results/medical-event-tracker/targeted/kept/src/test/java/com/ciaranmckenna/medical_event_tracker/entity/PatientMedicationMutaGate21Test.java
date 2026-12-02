package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate21Test {

    @Test
    void getPatientReturnsPatientSetOnEntity() {
        Patient patient = new Patient();
        Medication medication = new Medication();

        PatientMedication patientMedication = new PatientMedication(
                patient,
                medication,
                new BigDecimal("1.000"),
                "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));

        assertSame(patient, patientMedication.getPatient());

        PatientMedication empty = new PatientMedication();
        assertNull(empty.getPatient());

        Patient other = new Patient();
        empty.setPatient(other);
        assertSame(other, empty.getPatient());
    }
}
