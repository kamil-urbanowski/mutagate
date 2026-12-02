package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate3Test {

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
    void getAdverseReactionRate_handlesNormalZeroAndNullInputs() {
        // Normal case: 5 / 20 * 100 = 25.0
        assertEquals(25.0, build(20L, 5L).getAdverseReactionRate(), 1e-9);
        assertEquals(100.0, build(4L, 4L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(10L, 0L).getAdverseReactionRate(), 1e-9);

        // Guard cases return 0.0
        assertEquals(0.0, build(0L, 5L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(null, 5L).getAdverseReactionRate(), 1e-9);
        assertEquals(0.0, build(20L, null).getAdverseReactionRate(), 1e-9);
    }
}
