package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientCreateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate14Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public String sanitizeText(String input) {
            return input;
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return "clean:" + notes + ":" + maxLength;
        }
    }

    @Test
    void mapToEntitySetsSanitizedNotesOnPatient() {
        MapperServiceImpl mapper = new MapperServiceImpl(new StubSanitizer());

        PatientCreateRequest request = new PatientCreateRequest(
                "Jane",
                "Doe",
                LocalDate.of(1990, 1, 1),
                Patient.Gender.FEMALE,
                new BigDecimal("60.5"),
                new BigDecimal("170.0"),
                "some notes"
        );

        Patient patient = mapper.mapToEntity(request, new User());

        assertEquals("clean:some notes:500", patient.getNotes());
    }
}
