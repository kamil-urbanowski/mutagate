package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate2Test {

    @Test
    void constructor_assignsAllArgumentsAndInitialisesDefaults() {
        User user = new User();
        LocalDate dob = LocalDate.of(1990, 1, 1);

        Patient patient = new Patient("John", "Doe", dob, Patient.Gender.OTHER, user);

        assertEquals("John", patient.getFirstName());
        assertEquals("Doe", patient.getLastName());
        assertSame(dob, patient.getDateOfBirth());
        assertEquals(Patient.Gender.OTHER, patient.getGender());
        assertSame(user, patient.getUser());
        assertTrue(patient.isActive());
        assertNotNull(patient.getMedications());
        assertTrue(patient.getMedications().isEmpty());
        assertNull(patient.getId());
        assertNull(patient.getWeightKg());
        assertNull(patient.getHeightCm());
        assertNull(patient.getNotes());
        assertNull(patient.getCreatedAt());
        assertNull(patient.getUpdatedAt());
        assertNull(patient.getVersion());
        assertEquals("John Doe", patient.getFullName());
    }
}
