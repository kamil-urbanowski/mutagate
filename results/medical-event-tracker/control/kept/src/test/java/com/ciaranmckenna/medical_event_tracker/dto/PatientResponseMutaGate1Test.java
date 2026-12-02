package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientResponseMutaGate1Test {

    @Test
    void fromEntity_mapsAllFieldsAndMedicationCount() {
        Patient patient = new Patient(
            "Alice",
            "Walker",
            LocalDate.of(1985, 6, 15),
            Patient.Gender.FEMALE,
            new User()
        );
        patient.setWeightKg(new BigDecimal("65.0"));
        patient.setHeightCm(new BigDecimal("165.0"));
        patient.setNotes("Some notes");

        PatientResponse response = PatientResponse.fromEntity(patient, 7);

        assertEquals(patient.getId(), response.id());
        assertEquals("Alice", response.firstName());
        assertEquals("Walker", response.lastName());
        assertEquals(patient.getFullName(), response.fullName());
        assertEquals("Alice Walker", response.fullName());
        assertEquals(LocalDate.of(1985, 6, 15), response.dateOfBirth());
        assertEquals(patient.getAgeInYears(), response.ageInYears());
        assertEquals(Patient.Gender.FEMALE, response.gender());
        assertEquals(new BigDecimal("65.0"), response.weightKg());
        assertEquals(new BigDecimal("165.0"), response.heightCm());
        assertNotNull(response.bmi());
        assertEquals(patient.getBmiIfAvailable(), response.bmi());
        assertEquals("Some notes", response.notes());
        assertTrue(response.active());
        assertEquals(7, response.activeMedicationCount());
        assertEquals(patient.getCreatedAt(), response.createdAt());
        assertEquals(patient.getUpdatedAt(), response.updatedAt());

        // single-argument overload defaults medication count to zero
        PatientResponse defaultResponse = PatientResponse.fromEntity(patient);
        assertEquals(0, defaultResponse.activeMedicationCount());
        assertEquals(response.fullName(), defaultResponse.fullName());

        // inactive state is propagated
        patient.softDelete();
        PatientResponse inactive = PatientResponse.fromEntity(patient, 2);
        assertFalse(inactive.active());
        assertEquals(2, inactive.activeMedicationCount());

        // missing weight/height gives whatever the entity reports for BMI
        Patient bare = new Patient(
            "Bob",
            "Stone",
            LocalDate.of(2000, 1, 1),
            Patient.Gender.MALE,
            new User()
        );
        PatientResponse bareResponse = PatientResponse.fromEntity(bare, 1);
        assertNull(bareResponse.weightKg());
        assertNull(bareResponse.heightCm());
        assertNull(bareResponse.notes());
        assertEquals(bare.getBmiIfAvailable(), bareResponse.bmi());
    }
}
