package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate3Test {

    private MedicationImpactAnalysis build(Long eventsWithin24Hours, Long adverseReactionEvents) {
        LocalDateTime now = LocalDateTime.now();
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                eventsWithin24Hours,
                50.0,
                5L,
                adverseReactionEvents,
                50.0,
                0.5,
                Map.of("w", List.of(1L)),
                now
        );
    }

    @Test
    void hasConcerningSideEffects_boundaryAndNullAndZeroCases() {
        // Exactly 25% is not above the threshold
        assertFalse(build(100L, 25L).hasConcerningSideEffects());
        assertFalse(build(4L, 1L).hasConcerningSideEffects());

        // Just above 25%
        assertTrue(build(100L, 26L).hasConcerningSideEffects());
        assertTrue(build(3L, 1L).hasConcerningSideEffects());

        // Just below 25%
        assertFalse(build(100L, 24L).hasConcerningSideEffects());

        // All events adverse
        assertTrue(build(5L, 5L).hasConcerningSideEffects());

        // No adverse reactions
        assertFalse(build(10L, 0L).hasConcerningSideEffects());

        // Zero events guard (avoids division by zero)
        assertFalse(build(0L, 5L).hasConcerningSideEffects());

        // Null guards
        assertFalse(build(null, 5L).hasConcerningSideEffects());
        assertFalse(build(10L, null).hasConcerningSideEffects());
        assertFalse(build(null, null).hasConcerningSideEffects());
    }
}
