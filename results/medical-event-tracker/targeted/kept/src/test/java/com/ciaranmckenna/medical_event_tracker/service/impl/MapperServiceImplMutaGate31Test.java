package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperServiceImplMutaGate31Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityForUpdateDosageCopiesAdministrationTime() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime administrationTime = LocalDateTime.of(2024, 3, 15, 8, 30, 0);
        BigDecimal amount = new BigDecimal("2.500");

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id,
                patientId,
                medicationId,
                administrationTime,
                amount,
                "mg",
                null,
                true,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertEquals(administrationTime, result.getAdministrationTime());
        assertEquals(id, result.getId());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(amount, result.getDosageAmount());
        assertEquals("some notes", result.getNotes());
    }
}
