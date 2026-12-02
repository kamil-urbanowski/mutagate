package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate10Test {

    @Test
    void averageDosagesPerDay_dividesTotalDosagesByPeriodDays() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = start.plusDays(4);

        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                start,
                end,
                10L,
                2L,
                20.0,
                1L,
                1L,
                50.0,
                0.5,
                Map.of("week1", List.of(1L)),
                end
        );

        // 10 / 4 = 2.5 (multiplication would give 40.0)
        assertEquals(2.5, analysis.getAverageDosagesPerDay(), 0.0001);
    }
}
