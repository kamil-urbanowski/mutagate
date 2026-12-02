package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate43Test {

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
                Map.of("week1", List.of(1L)),
                now
        );
    }

    @Test
    void isHighlyEffective_boundaryAtExactlyThreshold() {
        // Exactly 0.7 must be considered highly effective (>= 0.7).
        // A mutation to > 0.7 would make this false.
        assertTrue(withScore(0.7).isHighlyEffective());
        assertFalse(withScore(0.69).isHighlyEffective());
        assertTrue(withScore(0.71).isHighlyEffective());
        assertFalse(withScore(null).isHighlyEffective());
    }
}
