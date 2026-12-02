package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate39Test {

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
                1L,
                adverseReactionEvents,
                50.0,
                0.5,
                Map.of("week1", List.of(1L)),
                now
        );
    }

    @Test
    void hasConcerningSideEffects_guardConditionsAndThreshold() {
        // Normal case above threshold: must be true
        assertTrue(build(10L, 5L).hasConcerningSideEffects());

        // Normal case below threshold: must be false
        assertFalse(build(10L, 2L).hasConcerningSideEffects());

        // Exactly at threshold (25%): must be false
        assertFalse(build(4L, 1L).hasConcerningSideEffects());

        // Zero events: guard returns false (would be Infinity > 0.25 otherwise)
        assertFalse(build(0L, 5L).hasConcerningSideEffects());

        // Null events: guard returns false
        assertFalse(build(null, 5L).hasConcerningSideEffects());

        // Null adverse reactions: guard returns false
        assertFalse(build(10L, null).hasConcerningSideEffects());
    }
}
