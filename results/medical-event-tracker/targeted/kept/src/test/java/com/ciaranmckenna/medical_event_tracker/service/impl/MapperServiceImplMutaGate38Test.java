package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate38Test {

    private static class MarkingSanitizer extends InputSanitizer {
        @Override
        public String sanitizeText(String input) {
            return "clean-" + input;
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return "notes-" + notes;
        }
    }

    @Test
    void updateEntityFromRequestSetsSanitizedFirstName() {
        MapperServiceImpl mapper = new MapperServiceImpl(new MarkingSanitizer());

        Patient patient = new Patient("OldFirst", "OldLast", LocalDate.of(1990, 1, 1),
                Patient.Gender.MALE, new User());

        PatientUpdateRequest request = new PatientUpdateRequest(
                "NewFirst",
                "NewLast",
                LocalDate.of(1985, 5, 5),
                Patient.Gender.FEMALE,
                new BigDecimal("70.5"),
                new BigDecimal("170.0"),
                "some notes");

        mapper.updateEntityFromRequest(patient, request);

        assertEquals("clean-NewFirst", patient.getFirstName());
        assertEquals("clean-NewLast", patient.getLastName());
    }
}
