package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate5Test {

    private MedicationImpactAnalysis build(Long eventsWithin24Hours, Long adverseReactionEvents) {
        LocalDateTime now = LocalDateTime.now();
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                20L,
                eventsWithin24Hours,
                40.0,
                5L,
                adverseReactionEvents,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void getAdverseReactionRate_computesPercentageAndHandlesGuards() {
        // Normal case: non-null, non-zero values must produce the real percentage
        assertEquals(30.0, build(10L, 3L).getAdverseReactionRate(), 0.0001);
        assertEquals(100.0, build(4L, 4L).getAdverseReactionRate(), 0.0001);

        // Guard cases return 0.0
        assertEquals(0.0, build(0L, 3L).getAdverseReactionRate(), 0.0001);
        assertEquals(0.0, build(10L, null).getAdverseReactionRate(), 0.0001);
        assertEquals(0.0, build(null, 3L).getAdverseReactionRate(), 0.0001);
    }
}
