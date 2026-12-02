package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.PatientCreateRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate12Test {

    @Test
    void mapToEntityCopiesWeightFromRequest() {
        InputSanitizer passThrough = new InputSanitizer() {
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
        };
        MapperServiceImpl mapper = new MapperServiceImpl(passThrough);

        PatientCreateRequest request = new PatientCreateRequest(
                "Jane",
                "Doe",
                LocalDate.of(1990, 1, 1),
                Patient.Gender.FEMALE,
                new BigDecimal("65.50"),
                new BigDecimal("170.00"),
                "some notes"
        );

        Patient patient = mapper.mapToEntity(request, new User());

        assertEquals(new BigDecimal("65.50"), patient.getWeightKg());
        assertEquals(new BigDecimal("170.00"), patient.getHeightCm());
    }
}
