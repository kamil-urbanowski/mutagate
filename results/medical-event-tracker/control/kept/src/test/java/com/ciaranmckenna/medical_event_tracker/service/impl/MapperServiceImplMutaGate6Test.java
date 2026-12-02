package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.*;
import com.ciaranmckenna.medical_event_tracker.entity.*;
import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MapperServiceImplMutaGate6Test {

    static class RecordingSanitizer extends InputSanitizer {
        final List<String> notesInputs = new ArrayList<>();
        final List<Integer> maxLengths = new ArrayList<>();
        int textCalls = 0;
        int medicalCalls = 0;

        @Override
        public String sanitizePatientNotes(String notes, int maxLength) {
            notesInputs.add(notes);
            maxLengths.add(maxLength);
            return "SANITIZED:" + notes;
        }

        @Override
        public String sanitizeText(String input) {
            textCalls++;
            return "TEXT:" + input;
        }

        @Override
        public String sanitizeMedicalData(String medicalText) {
            medicalCalls++;
            return "MED:" + medicalText;
        }
    }

    @Test
    void mapsUpdateDosageRequestFieldsAndSanitizesNotesOnly() {
        RecordingSanitizer sanitizer = new RecordingSanitizer();
        MapperServiceImpl service = new MapperServiceImpl(sanitizer);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 3, 5, 14, 30, 15);
        BigDecimal amount = new BigDecimal("12.345");
        DosageSchedule schedule = DosageSchedule.values()[0];

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id, patientId, medicationId, time, amount, "mg", schedule, true, "raw notes");

        MedicationDosage result = service.mapToEntity(request);

        assertEquals(id, result.getId());
        assertEquals(patientId, result.getPatientId());
        assertEquals(medicationId, result.getMedicationId());
        assertEquals(time, result.getAdministrationTime());
        assertEquals(amount, result.getDosageAmount());
        assertEquals(schedule, result.getSchedule());
        assertEquals("SANITIZED:raw notes", result.getNotes());

        assertEquals(List.of("raw notes"), sanitizer.notesInputs);
        assertEquals(List.of(1000), sanitizer.maxLengths);
        assertEquals(0, sanitizer.textCalls);
        assertEquals(0, sanitizer.medicalCalls);

        // The method does not copy the unit or administered flag from the request
        assertNotEquals("mg", result.getDosageUnit());
        assertFalse(result.isAdministered());
    }
}
