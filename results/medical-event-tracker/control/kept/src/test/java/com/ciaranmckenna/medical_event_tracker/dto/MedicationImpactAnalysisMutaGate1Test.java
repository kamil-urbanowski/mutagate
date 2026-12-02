package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate1Test {

    private MedicationImpactAnalysis build(Double score) {
        LocalDateTime now = LocalDateTime.now();
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                now.minusDays(10),
                now,
                10L,
                5L,
                50.0,
                2L,
                1L,
                50.0,
                score,
                Map.of("w", List.of(1L)),
                now
        );
    }

    @Test
    void getEffectivenessCategory_coversNullAndAllBoundaries() {
        assertEquals("UNKNOWN", build(null).getEffectivenessCategory());

        assertEquals("EXCELLENT", build(1.0).getEffectivenessCategory());
        assertEquals("EXCELLENT", build(0.8).getEffectivenessCategory());
        assertEquals("GOOD", build(0.79).getEffectivenessCategory());

        assertEquals("GOOD", build(0.6).getEffectivenessCategory());
        assertEquals("MODERATE", build(0.59).getEffectivenessCategory());

        assertEquals("MODERATE", build(0.4).getEffectivenessCategory());
        assertEquals("POOR", build(0.39).getEffectivenessCategory());

        assertEquals("POOR", build(0.2).getEffectivenessCategory());
        assertEquals("INEFFECTIVE", build(0.19).getEffectivenessCategory());

        assertEquals("INEFFECTIVE", build(0.0).getEffectivenessCategory());
        assertEquals("INEFFECTIVE", build(-0.5).getEffectivenessCategory());
    }
}
