package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate40Test {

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
                2L,
                adverseReactionEvents,
                60.0,
                0.5,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void hasConcerningSideEffects_respectsQuarterThreshold() {
        // 3/10 = 30% > 25% -> true (negated mutant would give false)
        assertTrue(build(10L, 3L).hasConcerningSideEffects());
        // 1/10 = 10% < 25% -> false (negated mutant would give true)
        assertFalse(build(10L, 1L).hasConcerningSideEffects());
        // 1/4 = exactly 25% -> not greater than, so false
        assertFalse(build(4L, 1L).hasConcerningSideEffects());
    }
}
