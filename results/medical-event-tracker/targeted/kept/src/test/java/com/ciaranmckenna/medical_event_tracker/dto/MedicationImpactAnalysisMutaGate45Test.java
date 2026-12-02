package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate45Test {

    private static MedicationImpactAnalysis withScore(Double score) {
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
    void isHighlyEffective_coversNullAboveBoundaryAndBelow() {
        assertFalse(withScore(null).isHighlyEffective());
        assertTrue(withScore(0.9).isHighlyEffective());
        assertTrue(withScore(0.7).isHighlyEffective());
        assertFalse(withScore(0.69).isHighlyEffective());
        assertFalse(withScore(0.0).isHighlyEffective());
    }
}
