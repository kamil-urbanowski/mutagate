package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate9Test {

    @Test
    void getMedicationReturnsCurrentMedicationAcrossConstructionAndSetter() {
        PatientMedication empty = new PatientMedication();
        assertNull(empty.getMedication());

        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);

        PatientMedication pm = new PatientMedication(
                null, first, new BigDecimal("1.5"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));

        assertSame(first, pm.getMedication());

        pm.setMedication(second);
        assertSame(second, pm.getMedication());
        assertNotSame(first, pm.getMedication());

        pm.setMedication(null);
        assertNull(pm.getMedication());
    }
}
