package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientCreateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MapperServiceImplMutaGate15Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeText(String input) {
            return input;
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            return medicalText;
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityForPatientCreateRequestReturnsPopulatedPatient() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());
        User user = new User("jdoe", "jdoe@example.com", "secret", "John", "Doe");
        LocalDate dob = LocalDate.of(1990, 5, 17);
        PatientCreateRequest request = new PatientCreateRequest(
                "Jane",
                "Smith",
                dob,
                Patient.Gender.FEMALE,
                new BigDecimal("65.50"),
                new BigDecimal("170.00"),
                "Some notes"
        );

        Patient patient = mapper.mapToEntity(request, user);

        assertNotNull(patient);
        assertEquals("Jane", patient.getFirstName());
        assertEquals("Smith", patient.getLastName());
        assertEquals(dob, patient.getDateOfBirth());
        assertEquals(Patient.Gender.FEMALE, patient.getGender());
        assertEquals(new BigDecimal("65.50"), patient.getWeightKg());
        assertEquals(new BigDecimal("170.00"), patient.getHeightCm());
        assertEquals("Some notes", patient.getNotes());
        assertSame(user, patient.getUser());
    }
}
