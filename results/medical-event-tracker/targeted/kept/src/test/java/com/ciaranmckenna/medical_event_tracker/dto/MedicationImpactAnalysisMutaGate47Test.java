package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate47Test {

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
                Map.of("week1", List.of(1L)),
                now
        );
    }

    @Test
    void showsGoodSymptomControl_boundaryAtFifty() {
        assertTrue(build(50.0).showsGoodSymptomControl());
        assertFalse(build(49.9).showsGoodSymptomControl());
        assertTrue(build(50.1).showsGoodSymptomControl());
        assertFalse(build(null).showsGoodSymptomControl());
    }
}
