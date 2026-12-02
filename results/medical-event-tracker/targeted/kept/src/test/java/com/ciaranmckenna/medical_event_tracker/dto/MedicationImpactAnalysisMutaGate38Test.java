package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate38Test {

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
                3L,
                adverseReactionEvents,
                60.0,
                0.5,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void hasConcerningSideEffects_coversGuardAndThresholdBranches() {
        // Normal case above threshold: 5/10 = 50% > 25%
        assertTrue(build(10L, 5L).hasConcerningSideEffects());

        // Normal case below threshold: 1/10 = 10%
        assertFalse(build(10L, 1L).hasConcerningSideEffects());

        // Null events within 24 hours
        assertFalse(build(null, 5L).hasConcerningSideEffects());

        // Zero events within 24 hours (would be Infinity > 0.25 without the guard)
        assertFalse(build(0L, 5L).hasConcerningSideEffects());

        // Null adverse reaction events
        assertFalse(build(10L, null).hasConcerningSideEffects());
    }
}
