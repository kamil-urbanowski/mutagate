package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate24Test {

    private MedicationImpactAnalysis withScore(Double score) {
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now(),
                10L,
                5L,
                50.0,
                2L,
                1L,
                60.0,
                score,
                Map.of("week1", List.of(1L, 2L)),
                LocalDateTime.now()
        );
    }

    @Test
    void getEffectivenessCategory_highScore_returnsExcellent() {
        assertEquals("EXCELLENT", withScore(0.8).getEffectivenessCategory());
        assertEquals("EXCELLENT", withScore(0.95).getEffectivenessCategory());
    }
}
