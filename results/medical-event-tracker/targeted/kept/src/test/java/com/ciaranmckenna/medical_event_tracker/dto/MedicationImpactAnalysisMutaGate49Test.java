package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate49Test {

    private MedicationImpactAnalysis create(Double symptomReductionPercentage) {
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
                symptomReductionPercentage,
                0.5,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void showsGoodSymptomControl_coversNullBoundaryAboveAndBelow() {
        assertFalse(create(null).showsGoodSymptomControl());
        assertTrue(create(50.0).showsGoodSymptomControl());
        assertTrue(create(75.5).showsGoodSymptomControl());
        assertFalse(create(49.9).showsGoodSymptomControl());
        assertFalse(create(0.0).showsGoodSymptomControl());
    }
}
