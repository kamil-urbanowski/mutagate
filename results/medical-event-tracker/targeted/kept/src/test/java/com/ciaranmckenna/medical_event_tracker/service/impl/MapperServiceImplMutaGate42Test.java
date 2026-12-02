package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate42Test {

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
    void updateEntityFromRequestSetsWeight() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        Patient patient = new Patient();
        patient.setWeightKg(new BigDecimal("10.00"));

        PatientUpdateRequest request = new PatientUpdateRequest(
                "Jane",
                "Doe",
                LocalDate.of(1990, 1, 1),
                Patient.Gender.FEMALE,
                new BigDecimal("72.50"),
                new BigDecimal("170.00"),
                "notes"
        );

        mapper.updateEntityFromRequest(patient, request);

        assertEquals(new BigDecimal("72.50"), patient.getWeightKg());
    }
}
