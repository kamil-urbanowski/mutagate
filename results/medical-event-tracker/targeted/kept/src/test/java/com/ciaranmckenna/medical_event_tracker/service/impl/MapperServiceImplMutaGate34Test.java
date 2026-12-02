package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate34Test {

    private static class StubSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return "sanitized:" + notes + ":" + maxLength;
        }
    }

    @Test
    void mapToEntityForUpdateDosageRequestReturnsPopulatedEntity() {
        MapperServiceImpl mapper = new MapperServiceImpl(new StubSanitizer());

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        BigDecimal amount = new BigDecimal("2.500");

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id, patientId, medicationId, time, amount, "mg", null, true, "note");

        MedicationDosage result = mapper.mapToEntity(request);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(amount, result.getDosageAmount());
        assertEquals("sanitized:note:1000", result.getNotes());
    }
}
