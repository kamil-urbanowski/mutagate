package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate25Test {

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
                60.0,
                score,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void getEffectivenessCategory_returnsGoodForScoreInGoodRange() {
        assertEquals("GOOD", withScore(0.7).getEffectivenessCategory());
    }
}
