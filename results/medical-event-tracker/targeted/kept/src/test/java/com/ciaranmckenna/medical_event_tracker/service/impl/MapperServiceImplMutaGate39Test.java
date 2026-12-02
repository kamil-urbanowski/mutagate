package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate39Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizeText(String input) {
            return input;
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void updateEntityFromRequestSetsLastName() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        Patient patient = new Patient();
        patient.setFirstName("OldFirst");
        patient.setLastName("OldLast");

        PatientUpdateRequest request = new PatientUpdateRequest(
                "NewFirst",
                "NewLast",
                LocalDate.of(1990, 5, 17),
                Patient.Gender.FEMALE,
                new BigDecimal("70.50"),
                new BigDecimal("170.00"),
                "some notes"
        );

        mapper.updateEntityFromRequest(patient, request);

        assertEquals("NewFirst", patient.getFirstName());
        assertEquals("NewLast", patient.getLastName());
    }
}
