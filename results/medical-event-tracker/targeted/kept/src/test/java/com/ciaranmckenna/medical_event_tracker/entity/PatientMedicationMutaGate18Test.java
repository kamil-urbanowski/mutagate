package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate18Test {

    @Test
    void getMedicationReturnsTheMedicationSetOnTheEntity() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        PatientMedication patientMedication = new PatientMedication(
                null,
                medication,
                new BigDecimal("1.000"),
                "mg",
                PatientMedication.Frequency.ONCE_DAILY,
                LocalDateTime.now().minusDays(1));

        assertSame(medication, patientMedication.getMedication());

        Medication other = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);
        patientMedication.setMedication(other);
        assertSame(other, patientMedication.getMedication());

        patientMedication.setMedication(null);
        assertNull(patientMedication.getMedication());
    }
}
