package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate42Test {

    private MedicationImpactAnalysis create(Long eventsWithin24Hours, Long adverseReactionEvents) {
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
    void hasConcerningSideEffects_reflectsAdverseReactionRatio() {
        // 1 of 10 = 10%, below the 25% threshold -> false (mutant returning true would fail)
        assertFalse(create(10L, 1L).hasConcerningSideEffects());
        // exactly 25% is not above the threshold -> false
        assertFalse(create(4L, 1L).hasConcerningSideEffects());
        // 5 of 10 = 50%, above threshold -> true
        assertTrue(create(10L, 5L).hasConcerningSideEffects());
    }
}
