package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationCorrelationAnalysisMutaGate5Test {

    private MedicationCorrelationAnalysis build(Map<MedicalEventSeverity, Long> severityCounts) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                5L,
                50.0,
                0.5,
                Map.of(MedicalEventCategory.SYMPTOM, 1L),
                severityCounts,
                LocalDateTime.now()
        );
    }

    @Test
    void getMostCommonEventSeverity_handlesPopulatedEmptyAndNullMaps() {
        MedicationCorrelationAnalysis populated = build(Map.of(
                MedicalEventSeverity.MILD, 2L,
                MedicalEventSeverity.SEVERE, 9L,
                MedicalEventSeverity.MODERATE, 4L
        ));
        assertEquals(MedicalEventSeverity.SEVERE, populated.getMostCommonEventSeverity());

        MedicationCorrelationAnalysis empty = build(Map.of());
        assertNull(empty.getMostCommonEventSeverity());

        MedicationCorrelationAnalysis nullMap = build(null);
        assertNull(nullMap.getMostCommonEventSeverity());
    }
}
