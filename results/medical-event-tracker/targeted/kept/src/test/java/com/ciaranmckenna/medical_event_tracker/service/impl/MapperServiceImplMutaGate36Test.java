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

class MapperServiceImplMutaGate36Test {

    @Test
    void mapToResponseReturnsResponseMatchingPatient() {
        MapperServiceImpl mapper = new MapperServiceImpl(new InputSanitizer());

        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        Patient patient = new Patient("Jane", "Smith", LocalDate.of(1990, 5, 15),
                Patient.Gender.FEMALE, user);
        patient.setWeightKg(new BigDecimal("65.50"));
        patient.setHeightCm(new BigDecimal("170.00"));
        patient.setNotes("Some notes");

        PatientResponse response = mapper.mapToResponse(patient);

        assertNotNull(response);
        assertEquals("Jane", response.firstName());
        assertEquals("Smith", response.lastName());
        assertEquals(LocalDate.of(1990, 5, 15), response.dateOfBirth());
        assertEquals(Patient.Gender.FEMALE, response.gender());
        assertEquals(new BigDecimal("65.50"), response.weightKg());
        assertEquals(new BigDecimal("170.00"), response.heightCm());
        assertEquals("Some notes", response.notes());
    }
}
