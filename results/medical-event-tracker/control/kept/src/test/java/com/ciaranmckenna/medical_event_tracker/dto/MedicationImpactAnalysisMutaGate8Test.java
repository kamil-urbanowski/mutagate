package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate8Test {

    private MedicationImpactAnalysis build(Double symptomReduction) {
        LocalDateTime now = LocalDateTime.now();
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
                Map.of("w", List.of(1L)),
                now
        );
    }

    @Test
    void showsGoodSymptomControl_boundaryAndNullBehavior() {
        // exactly at boundary: inclusive
        assertTrue(build(50.0).showsGoodSymptomControl());
        // just below boundary
        assertFalse(build(49.99).showsGoodSymptomControl());
        // just above boundary
        assertTrue(build(50.01).showsGoodSymptomControl());
        // well above
        assertTrue(build(100.0).showsGoodSymptomControl());
        // zero and negative
        assertFalse(build(0.0).showsGoodSymptomControl());
        assertFalse(build(-10.0).showsGoodSymptomControl());
        // null
        assertFalse(build(null).showsGoodSymptomControl());
    }
}
