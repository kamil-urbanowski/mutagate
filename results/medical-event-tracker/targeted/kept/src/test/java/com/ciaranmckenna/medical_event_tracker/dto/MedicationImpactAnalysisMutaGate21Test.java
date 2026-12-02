package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate21Test {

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
                50.0,
                score,
                Map.of("week1", List.of(1L)),
                LocalDateTime.now()
        );
    }

    @Test
    void effectivenessCategory_moderateBand() {
        assertEquals("MODERATE", withScore(0.5).getEffectivenessCategory());
        assertEquals("MODERATE", withScore(0.4).getEffectivenessCategory());
        assertEquals("MODERATE", withScore(0.59).getEffectivenessCategory());
        assertEquals("POOR", withScore(0.3).getEffectivenessCategory());
        assertEquals("GOOD", withScore(0.6).getEffectivenessCategory());
    }
}
