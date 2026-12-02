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
                50.0,
                0.5,
                Map.of("w", List.of(1L)),
                LocalDateTime.now()
        );
    }

    @Test
    void getAdverseReactionRate_computesPercentageAndHandlesNullsAndZero() {
        assertEquals(25.0, build(8L, 2L).getAdverseReactionRate(), 1e-9);
        assertEquals(100.0, build(4L, 4L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(5L, 0L).getAdverseReactionRate(), 1e-9);
        assertEquals(150.0, build(2L, 3L).getAdverseReactionRate(), 1e-9);
        assertEquals(100.0 / 3.0, build(3L, 1L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(0L, 5L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(null, 5L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(5L, null).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(null, null).getAdverseReactionRate(), 1e-9);
    }
}
