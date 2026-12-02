package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate33Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return "clean[" + notes + "|" + maxLength + "]";
        }
    }

    @Test
    void updateDosageRequestMapsSanitizedNotes() {
        MapperServiceImpl mapper = new MapperServiceImpl(new StubSanitizer());

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2024, 1, 2, 3, 4),
                new BigDecimal("5.5"),
                "mg",
                null,
                true,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals("clean[some notes|1000]", result.getNotes());
    }
}
