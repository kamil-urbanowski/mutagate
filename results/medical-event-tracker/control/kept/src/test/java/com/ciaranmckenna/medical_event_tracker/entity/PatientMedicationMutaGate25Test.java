package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate25Test {

    @Test
    void setMedicationReplacesAndClearsMedication() {
        PatientMedication pm = new PatientMedication();
        assertNull(pm.getMedication());

        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);

        pm.setMedication(first);
        assertSame(first, pm.getMedication());

        pm.setMedication(second);
        assertSame(second, pm.getMedication());

        pm.setMedication(null);
        assertNull(pm.getMedication());
    }
}
