package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate6Test {

    @Test
    void getAdverseReactionRate_returnsPercentageOfAdverseReactionsOverEvents() {
        LocalDateTime now = LocalDateTime.now();
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(10),
                now,
                20L,
                8L,
                40.0,
                5L,
                2L,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                now
        );

        assertEquals(25.0, analysis.getAdverseReactionRate(), 0.0001);
    }
}
