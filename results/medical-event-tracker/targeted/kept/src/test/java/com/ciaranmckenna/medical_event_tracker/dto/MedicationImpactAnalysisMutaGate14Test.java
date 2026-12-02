package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate14Test {

    @Test
    void effectivenessScoreExactlyAtExcellentBoundaryIsExcellent() {
        LocalDateTime now = LocalDateTime.now();
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                4L,
                40.0,
                2L,
                1L,
                60.0,
                0.8,
                Map.of("week1", List.of(1L, 2L)),
                now
        );

        assertEquals("EXCELLENT", analysis.getEffectivenessCategory());
    }
}
