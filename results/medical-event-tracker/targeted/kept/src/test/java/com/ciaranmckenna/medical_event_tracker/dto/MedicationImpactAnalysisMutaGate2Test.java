package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate2Test {

    @Test
    void getAdverseReactionRate_returnsPercentage() {
        LocalDateTime now = LocalDateTime.now();
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                8L,
                50.0,
                3L,
                2L,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                now
        );

        assertEquals(25.0, analysis.getAdverseReactionRate(), 1e-9);
    }
}
