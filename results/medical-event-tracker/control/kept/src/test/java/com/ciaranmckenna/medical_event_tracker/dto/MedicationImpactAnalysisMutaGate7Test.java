package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate7Test {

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
    void isHighlyEffective_boundaryAndNullBehavior() {
        // exactly at the threshold is considered highly effective
        assertTrue(withScore(0.7).isHighlyEffective());
        // just below threshold is not
        assertFalse(withScore(0.6999).isHighlyEffective());
        // above threshold
        assertTrue(withScore(0.71).isHighlyEffective());
        assertTrue(withScore(1.0).isHighlyEffective());
        // low and zero/negative values
        assertFalse(withScore(0.0).isHighlyEffective());
        assertFalse(withScore(-0.5).isHighlyEffective());
        // null score must not throw and returns false
        assertFalse(withScore(null).isHighlyEffective());
    }
}
