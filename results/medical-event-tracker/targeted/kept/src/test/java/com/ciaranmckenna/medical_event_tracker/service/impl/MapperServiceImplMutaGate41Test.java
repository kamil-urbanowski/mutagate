package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate41Test {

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
    void updateEntityFromRequestCopiesGenderOntoEntity() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        Patient patient = new Patient(
                "Old", "Name", LocalDate.of(2000, 1, 1), Patient.Gender.MALE, new User());

        PatientUpdateRequest request = new PatientUpdateRequest(
                "New",
                "Person",
                LocalDate.of(1990, 5, 5),
                Patient.Gender.FEMALE,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                "some notes");

        mapper.updateEntityFromRequest(patient, request);

        assertEquals(Patient.Gender.FEMALE, patient.getGender());
        assertEquals("New", patient.getFirstName());
        assertEquals("Person", patient.getLastName());
    }
}
