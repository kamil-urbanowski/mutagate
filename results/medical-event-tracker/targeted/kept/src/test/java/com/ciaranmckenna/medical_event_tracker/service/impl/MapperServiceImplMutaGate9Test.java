package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.*;
import com.ciaranmckenna.medical_event_tracker.entity.*;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MapperServiceImplMutaGate9Test {

    private static class PassThroughSanitizer extends InputSanitizer {
        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            return notes;
        }
    }

    @Test
    void mapToEntityForCreateDosageRequestCopiesSchedule() {
        MapperServiceImpl mapper = new MapperServiceImpl(new PassThroughSanitizer());

        DosageSchedule schedule = DosageSchedule.values()[DosageSchedule.values().length - 1];
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4);

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId,
                medicationId,
                time,
                new BigDecimal("2.5"),
                "mg",
                schedule,
                false,
                "some notes"
        );

        MedicationDosage result = mapper.mapToEntity(request);

        assertNotNull(result);
        assertNotNull(result.getSchedule());
        assertEquals(schedule, result.getSchedule());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(new BigDecimal("2.5"), result.getDosageAmount());
        assertEquals("some notes", result.getNotes());
    }
}
