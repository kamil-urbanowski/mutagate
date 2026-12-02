package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientUpdateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate44Test {

    private static class StubSanitizer extends InputSanitizer {
        int lastMaxLength = -1;

        @Override
        public String sanitizeText(String input) {
            return input;
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            lastMaxLength = maxLength;
            return "sanitized:" + notes;
        }
    }

    @Test
    void updateEntityFromRequestSetsSanitizedNotes() {
        StubSanitizer sanitizer = new StubSanitizer();
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        Patient patient = new Patient();
        patient.setNotes("old notes");

        PatientUpdateRequest request = new PatientUpdateRequest(
                "Jane",
                "Doe",
                LocalDate.of(1990, 1, 1),
                Patient.Gender.FEMALE,
                new BigDecimal("60.5"),
                new BigDecimal("170.0"),
                "new notes"
        );

        mapper.updateEntityFromRequest(patient, request);

        assertEquals("sanitized:new notes", patient.getNotes());
        assertEquals(500, sanitizer.lastMaxLength);
    }
}
