package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate37Test {

    private static MedicationImpactAnalysis build(Long eventsWithin24Hours, Long adverseReactionEvents) {
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L));
        LocalDateTime now = LocalDateTime.now();
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(10),
                now,
                10L,
                eventsWithin24Hours,
                50.0,
                2L,
                adverseReactionEvents,
                60.0,
                0.5,
                trends,
                now
        );
    }

    @Test
    void hasConcerningSideEffects_guardsAndThreshold() {
        // Normal case above the threshold: 5/10 = 50% > 25%
        assertTrue(build(10L, 5L).hasConcerningSideEffects());

        // Normal case below the threshold: 1/10 = 10%
        assertFalse(build(10L, 1L).hasConcerningSideEffects());

        // Exactly at the threshold is not concerning: 25/100 = 25%
        assertFalse(build(100L, 25L).hasConcerningSideEffects());

        // Null events within 24 hours: guard returns false
        assertFalse(build(null, 5L).hasConcerningSideEffects());

        // Zero events: guard returns false (otherwise division gives Infinity)
        assertFalse(build(0L, 5L).hasConcerningSideEffects());

        // Null adverse reaction events: guard returns false
        assertFalse(build(10L, null).hasConcerningSideEffects());
    }
}
