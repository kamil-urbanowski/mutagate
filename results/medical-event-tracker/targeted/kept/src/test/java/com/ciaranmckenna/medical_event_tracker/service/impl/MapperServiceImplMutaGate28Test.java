package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate28Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityForUpdateDosageRequestCopiesPatientId() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 5, 1, 10, 30);

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id,
                patientId,
                medicationId,
                time,
                new BigDecimal("2.5"),
                "mg",
                null,
                false,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals(id, result.getId());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(new BigDecimal("2.5"), result.getDosageAmount());
        assertEquals("some notes", result.getNotes());
    }
}
