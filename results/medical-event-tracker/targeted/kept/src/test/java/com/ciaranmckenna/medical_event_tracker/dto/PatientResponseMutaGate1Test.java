package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientResponseMutaGate1Test {

    @Test
    void fromEntityWithoutCountReturnsResponseWithZeroMedications() {
        Patient patient = new Patient(
            "John",
            "Doe",
            LocalDate.of(1990, 1, 1),
            Patient.Gender.MALE,
            null
        );
        patient.setWeightKg(new BigDecimal("75.5"));
        patient.setHeightCm(new BigDecimal("180.0"));
        patient.setNotes("Some notes");

        PatientResponse response = PatientResponse.fromEntity(patient);

        assertNotNull(response);
        assertEquals(0, response.activeMedicationCount());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(LocalDate.of(1990, 1, 1), response.dateOfBirth());
        assertEquals(Patient.Gender.MALE, response.gender());
        assertEquals(new BigDecimal("75.5"), response.weightKg());
        assertEquals(new BigDecimal("180.0"), response.heightCm());
        assertEquals("Some notes", response.notes());
        assertTrue(response.active());
    }
}
