package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientResponse;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapperServiceImplMutaGate9Test {

    @Test
    void mapToResponseCopiesPatientFieldsIntoResponse() {
        MapperServiceImpl mapper = new MapperServiceImpl(new InputSanitizer());

        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        LocalDate dob = LocalDate.now().minusYears(30);
        Patient patient = new Patient("Jane", "Smith", dob, Patient.Gender.FEMALE, user);
        patient.setWeightKg(new BigDecimal("65.50"));
        patient.setHeightCm(new BigDecimal("170.00"));
        patient.setNotes("Some notes");

        PatientResponse response = mapper.mapToResponse(patient);

        assertNotNull(response);
        assertEquals(patient.getId(), response.id());
        assertEquals("Jane", response.firstName());
        assertEquals("Smith", response.lastName());
        assertEquals(patient.getFullName(), response.fullName());
        assertEquals(dob, response.dateOfBirth());
        assertEquals(30, response.ageInYears());
        assertEquals(Patient.Gender.FEMALE, response.gender());
        assertEquals(new BigDecimal("65.50"), response.weightKg());
        assertEquals(new BigDecimal("170.00"), response.heightCm());
        assertEquals("Some notes", response.notes());
        assertEquals(patient.isActive(), response.active());
        assertTrue(response.activeMedicationCount() >= 0);
    }
}
