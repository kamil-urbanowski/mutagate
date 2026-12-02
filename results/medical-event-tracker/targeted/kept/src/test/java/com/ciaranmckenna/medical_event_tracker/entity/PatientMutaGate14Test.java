package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate14Test {

    @Test
    void getMedications_returnsTheStoredSet() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, new User());

        assertTrue(patient.getMedications().isEmpty());

        PatientMedication medication = new PatientMedication(
                patient, null, new BigDecimal("5.00"), "mg",
                PatientMedication.Frequency.ONCE_DAILY, LocalDateTime.now());

        Set<PatientMedication> medications = new HashSet<>();
        medications.add(medication);
        patient.setMedications(medications);

        assertSame(medications, patient.getMedications());
        assertEquals(1, patient.getMedications().size());
        assertTrue(patient.getMedications().contains(medication));
    }
}
