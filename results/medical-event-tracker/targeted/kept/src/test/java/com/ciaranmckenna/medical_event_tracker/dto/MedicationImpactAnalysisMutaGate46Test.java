package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate46Test {

    private MedicationImpactAnalysis create(Double effectivenessScore) {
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
                40.0,
                effectivenessScore,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void isHighlyEffective_trueOnlyWhenScoreAtOrAboveThreshold() {
        assertTrue(create(0.7).isHighlyEffective());
        assertTrue(create(0.95).isHighlyEffective());
        assertFalse(create(0.69).isHighlyEffective());
        assertFalse(create(0.0).isHighlyEffective());
        assertFalse(create(null).isHighlyEffective());
    }
}
