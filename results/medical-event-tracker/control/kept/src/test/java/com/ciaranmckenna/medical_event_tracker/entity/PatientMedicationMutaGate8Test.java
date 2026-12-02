package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMedicationMutaGate8Test {

    @Test
    void getPatientReturnsPatientFromConstructorThenSetterAndNullByDefault() {
        PatientMedication empty = new PatientMedication();
        assertNull(empty.getPatient());

        Patient first = new Patient();
        Medication medication = new Medication();
        PatientMedication pm = new PatientMedication(first, medication, new BigDecimal("1.000"),
                "mg", PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now().minusDays(1));
        assertSame(first, pm.getPatient());

        Patient second = new Patient();
        pm.setPatient(second);
        assertSame(second, pm.getPatient());

        pm.setPatient(null);
        assertNull(pm.getPatient());
    }
}
