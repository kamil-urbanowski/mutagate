package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate37Test {

    @Test
    void toStringShowsMedicationNameWhenPresentAndNullWhenAbsent() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        PatientMedication withMedication = new PatientMedication(
                null, medication, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        String present = withMedication.toString();
        assertTrue(present.contains(", medication=Aspirin,"), present);

        PatientMedication withoutMedication = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        String absent = withoutMedication.toString();
        assertTrue(absent.contains(", medication=null,"), absent);
    }
}
