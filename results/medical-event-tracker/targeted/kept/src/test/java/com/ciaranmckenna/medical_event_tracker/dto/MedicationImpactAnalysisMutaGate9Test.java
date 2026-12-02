package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate9Test {

    @Test
    void getAnalysisPeriodDays_returnsWholeDaysBetweenStartAndEnd() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 11, 0, 0);

        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                start,
                end,
                20L,
                5L,
                25.0,
                2L,
                1L,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                LocalDateTime.of(2024, 1, 12, 0, 0)
        );

        assertEquals(10L, analysis.getAnalysisPeriodDays());
        assertEquals(2.0, analysis.getAverageDosagesPerDay());
    }
}
