package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate48Test {

    private static MedicationImpactAnalysis build(Double symptomReduction) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L));
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                5L,
                50.0,
                2L,
                1L,
                symptomReduction,
                0.5,
                trends,
                now
        );
    }

    @Test
    void showsGoodSymptomControl_coversNullBoundaryAboveAndBelow() {
        assertTrue(build(80.0).showsGoodSymptomControl());
        assertTrue(build(50.0).showsGoodSymptomControl());
        assertFalse(build(49.9).showsGoodSymptomControl());
        assertFalse(build(0.0).showsGoodSymptomControl());
        assertFalse(build(null).showsGoodSymptomControl());
    }
}
