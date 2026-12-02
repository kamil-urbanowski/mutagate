package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate4Test {

    private MedicationImpactAnalysis build(Long eventsWithin24Hours, Long adverseReactionEvents) {
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now(),
                10L,
                eventsWithin24Hours,
                50.0,
                3L,
                adverseReactionEvents,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                LocalDateTime.now()
        );
    }

    @Test
    void getAdverseReactionRate_coversAllGuardBranches() {
        // Normal case: 5 / 20 * 100 = 25.0
        assertEquals(25.0, build(20L, 5L).getAdverseReactionRate(), 0.0001);

        // Different values to ensure real computation
        assertEquals(100.0, build(4L, 4L).getAdverseReactionRate(), 0.0001);

        // Zero adverse reactions with non-zero events
        assertEquals(0.0, build(10L, 0L).getAdverseReactionRate(), 0.0001);

        // Zero events returns 0.0
        assertEquals(0.0, build(0L, 5L).getAdverseReactionRate(), 0.0001);

        // Null events returns 0.0
        assertEquals(0.0, build(null, 5L).getAdverseReactionRate(), 0.0001);

        // Null adverse reactions returns 0.0
        assertEquals(0.0, build(20L, null).getAdverseReactionRate(), 0.0001);
    }
}
