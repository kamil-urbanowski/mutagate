package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate20Test {

    private MedicationImpactAnalysis build(Double score) {
        LocalDateTime now = LocalDateTime.of(2024, 1, 31, 12, 0);
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                4L,
                40.0,
                2L,
                1L,
                50.0,
                score,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void effectivenessCategory_goodRangeAndNeighbours() {
        assertEquals("EXCELLENT", build(0.85).getEffectivenessCategory());
        assertEquals("GOOD", build(0.7).getEffectivenessCategory());
        assertEquals("GOOD", build(0.6).getEffectivenessCategory());
        assertEquals("MODERATE", build(0.5).getEffectivenessCategory());
    }
}
