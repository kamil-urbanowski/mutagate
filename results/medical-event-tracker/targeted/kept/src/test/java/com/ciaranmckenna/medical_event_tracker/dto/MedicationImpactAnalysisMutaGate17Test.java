package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate17Test {

    private MedicationImpactAnalysis withScore(Double score) {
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
                50.0,
                score,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void effectivenessCategory_atExactLowerBoundaryOfPoor_isPoor() {
        assertEquals("POOR", withScore(0.2).getEffectivenessCategory());
        assertEquals("INEFFECTIVE", withScore(0.19).getEffectivenessCategory());
        assertEquals("MODERATE", withScore(0.4).getEffectivenessCategory());
    }
}
