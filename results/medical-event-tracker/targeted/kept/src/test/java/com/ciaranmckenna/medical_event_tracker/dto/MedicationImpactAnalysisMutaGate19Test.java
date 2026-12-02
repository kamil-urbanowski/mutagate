package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate19Test {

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
    void effectivenessCategory_excellentAtAndAboveThreshold_goodBelow() {
        assertEquals("EXCELLENT", withScore(0.8).getEffectivenessCategory());
        assertEquals("EXCELLENT", withScore(0.95).getEffectivenessCategory());
        assertEquals("EXCELLENT", withScore(1.0).getEffectivenessCategory());
        assertEquals("GOOD", withScore(0.79).getEffectivenessCategory());
        assertEquals("GOOD", withScore(0.6).getEffectivenessCategory());
        assertEquals("UNKNOWN", withScore(null).getEffectivenessCategory());
    }
}
