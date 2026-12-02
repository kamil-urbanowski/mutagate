package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicalEventRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MapperServiceImplMutaGate5Test {

    private static class RecordingSanitizer extends InputSanitizer {
        final List<String> medicalInputs = new ArrayList<>();

        @Override
        public String sanitizeMedicalData(String medicalText) {
            medicalInputs.add(medicalText);
            return "MED[" + medicalText + "]";
        }

        @Override
        public String sanitizeText(String input) {
            return "TEXT[" + input + "]";
        }

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return "NOTES[" + notes + "]";
        }
    }

    @Test
    void mapToEntityFromCreateMedicalEventRequestSanitizesTextAndCopiesOtherFields() {
        RecordingSanitizer sanitizer = new RecordingSanitizer();
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime eventTime = LocalDateTime.of(2024, 5, 17, 8, 30, 15);
        BigDecimal weight = new BigDecimal("72.50");
        BigDecimal height = new BigDecimal("180.25");
        BigDecimal dosage = new BigDecimal("12.75");

        CreateMedicalEventRequest request = new CreateMedicalEventRequest(
                patientId, medicationId, eventTime,
                "Headache", "Mild pain",
                null, null,
                weight, height, dosage);

        MedicalEvent event = mapper.mapToEntity(request);

        assertNull(event.getId());
        assertEquals(patientId, event.getPatientId());
        assertEquals(medicationId, event.getMedicationId());
        assertEquals(eventTime, event.getEventTime());
        assertEquals("MED[Headache]", event.getTitle());
        assertEquals("MED[Mild pain]", event.getDescription());
        assertEquals(List.of("Headache", "Mild pain"), sanitizer.medicalInputs);
        assertNull(event.getSeverity());
        assertNull(event.getCategory());
        assertSame(weight, event.getWeightKg());
        assertSame(height, event.getHeightCm());
        assertSame(dosage, event.getDosageGiven());

        CreateMedicalEventRequest sparse = new CreateMedicalEventRequest(
                patientId, null, eventTime,
                "Title", null,
                null, null,
                weight, null, BigDecimal.ZERO);

        MedicalEvent sparseEvent = mapper.mapToEntity(sparse);

        assertNull(sparseEvent.getMedicationId());
        assertNull(sparseEvent.getHeightCm());
        assertEquals("MED[null]", sparseEvent.getDescription());
        assertEquals(BigDecimal.ZERO, sparseEvent.getDosageGiven());
    }
}
