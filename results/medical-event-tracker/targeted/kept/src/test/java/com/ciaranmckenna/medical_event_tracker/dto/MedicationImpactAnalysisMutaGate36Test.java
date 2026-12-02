package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationImpactAnalysisMutaGate36Test {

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
                50.0,
                0.5,
                Map.of("week1", List.of(1L)),
                now
        );
    }

    @Test
    void hasConcerningSideEffects_usesDivisionNotMultiplication() {
        // Ratio 1/10 = 0.1 (not concerning); a multiplication mutant would give 10 > 0.25
        assertFalse(create(10L, 1L).hasConcerningSideEffects());
        // Ratio 3/4 = 0.75 (concerning)
        assertTrue(create(4L, 3L).hasConcerningSideEffects());
    }
}
