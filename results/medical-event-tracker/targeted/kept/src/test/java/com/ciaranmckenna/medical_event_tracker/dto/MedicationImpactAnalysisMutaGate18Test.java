package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate18Test {

    private MedicationImpactAnalysis build(Double effectivenessScore) {
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L, 2L));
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
                effectivenessScore,
                trends,
                LocalDateTime.now()
        );
    }

    @Test
    void getEffectivenessCategory_handlesNullAndNonNullScores() {
        assertEquals("UNKNOWN", build(null).getEffectivenessCategory());
        assertEquals("EXCELLENT", build(0.9).getEffectivenessCategory());
        assertEquals("GOOD", build(0.65).getEffectivenessCategory());
        assertEquals("MODERATE", build(0.45).getEffectivenessCategory());
        assertEquals("POOR", build(0.25).getEffectivenessCategory());
        assertEquals("INEFFECTIVE", build(0.1).getEffectivenessCategory());
    }
}
