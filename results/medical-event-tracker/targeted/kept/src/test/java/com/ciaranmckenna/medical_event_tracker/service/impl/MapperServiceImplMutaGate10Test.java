package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate10Test {

    private static class StubSanitizer extends InputSanitizer {
        int capturedMaxLength = -1;

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            capturedMaxLength = maxLength;
            return "sanitized:" + notes;
        }
    }

    @Test
    void mapToEntityForCreateDosageSetsSanitizedNotes() {
        StubSanitizer sanitizer = new StubSanitizer();
        MapperServiceImpl mapper = new MapperServiceImpl(sanitizer);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId,
                medicationId,
                time,
                new BigDecimal("5.5"),
                "mg",
                null,
                false,
                "take with food"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals("sanitized:take with food", result.getNotes());
        assertEquals(1000, sanitizer.capturedMaxLength);
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
    }
}
