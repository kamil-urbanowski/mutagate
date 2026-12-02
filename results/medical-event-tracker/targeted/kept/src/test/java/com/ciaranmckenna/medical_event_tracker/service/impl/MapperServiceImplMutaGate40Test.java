package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate40Test {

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
    void updateEntityFromRequestSetsDateOfBirth() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        Patient patient = new Patient();
        patient.setDateOfBirth(LocalDate.of(1990, 1, 1));

        LocalDate newDob = LocalDate.of(2001, 5, 17);
        PatientUpdateRequest request = new PatientUpdateRequest(
                "Jane",
                "Doe",
                newDob,
                Patient.Gender.FEMALE,
                new BigDecimal("60.5"),
                new BigDecimal("170.0"),
                "notes"
        );

        mapper.updateEntityFromRequest(patient, request);

        assertEquals(newDob, patient.getDateOfBirth());
    }
}
