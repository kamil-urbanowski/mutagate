package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationCorrelationAnalysisMutaGate4Test {

    @Test
    void getMostCommonEventSeverity_returnsHighestCountSeverityAndNullWhenEmptyOrNull() {
        MedicationCorrelationAnalysis nonEmpty = new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                6L,
                60.0,
                0.5,
                Map.of(MedicalEventCategory.SYMPTOM, 3L),
                Map.of(
                        MedicalEventSeverity.MILD, 1L,
                        MedicalEventSeverity.MODERATE, 4L,
                        MedicalEventSeverity.SEVERE, 2L
                ),
                LocalDateTime.now()
        );
        assertEquals(MedicalEventSeverity.MODERATE, nonEmpty.getMostCommonEventSeverity());

        MedicationCorrelationAnalysis empty = new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                0L,
                0L,
                0.0,
                0.0,
                Map.of(),
                Map.of(),
                LocalDateTime.now()
        );
        assertNull(empty.getMostCommonEventSeverity());

        MedicationCorrelationAnalysis nullMap = new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                0L,
                0L,
                0.0,
                0.0,
                null,
                null,
                LocalDateTime.now()
        );
        assertNull(nullMap.getMostCommonEventSeverity());
    }
}
