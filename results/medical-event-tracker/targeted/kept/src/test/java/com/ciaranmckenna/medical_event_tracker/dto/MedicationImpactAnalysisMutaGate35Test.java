package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate35Test {

    private MedicationImpactAnalysis build(long eventsWithin24Hours, long adverseReactionEvents) {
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
                60.0,
                0.5,
                Map.of("week1", List.of(1L)),
                now
        );
    }

    @Test
    void hasConcerningSideEffects_boundaryAtExactlyQuarter() {
        // Exactly 25% (1/4 = 0.25) is not concerning; strictly greater is required
        assertFalse(build(4L, 1L).hasConcerningSideEffects());
        // Just above 25% is concerning
        assertTrue(build(3L, 1L).hasConcerningSideEffects());
        // Below 25% is not concerning
        assertFalse(build(5L, 1L).hasConcerningSideEffects());
    }
}
