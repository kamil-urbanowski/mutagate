package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate1Test {

    @Test
    void getAdverseReactionRate_dividesAdverseEventsByTotalEventsAsPercentage() {
        LocalDateTime now = LocalDateTime.now();
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                45L,
                20L,
                26.7,
                15L,
                5L,
                66.7,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                now
        );

        assertEquals(25.0, analysis.getAdverseReactionRate(), 0.0001);
    }
}
