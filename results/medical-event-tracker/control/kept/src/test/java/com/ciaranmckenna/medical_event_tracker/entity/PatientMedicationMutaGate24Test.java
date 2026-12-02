package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate24Test {

    @Test
    void setPatientReplacesAndClearsPatientWithoutAffectingOtherFields() {
        Patient first = new Patient();
        Patient second = new Patient();
        Medication medication = new Medication();
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        PatientMedication pm = new PatientMedication(first, medication, new BigDecimal("5.000"),
                "mg", PatientMedication.Frequency.ONCE_DAILY, start);

        assertSame(first, pm.getPatient());

        pm.setPatient(second);
        assertSame(second, pm.getPatient());
        assertSame(medication, pm.getMedication());
        assertSame(start, pm.getStartDate());

        pm.setPatient(null);
        assertNull(pm.getPatient());
        assertSame(medication, pm.getMedication());
    }
}
