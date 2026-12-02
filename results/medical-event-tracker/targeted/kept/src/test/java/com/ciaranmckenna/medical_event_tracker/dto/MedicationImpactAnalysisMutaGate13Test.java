package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate13Test {

    @Test
    void averageDosagesPerDay_isTotalDosagesDividedByPeriodDays() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = start.plusDays(10);

        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                start,
                end,
                25L,
                10L,
                40.0,
                5L,
                2L,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                end
        );

        assertEquals(2.5, analysis.getAverageDosagesPerDay(), 1e-9);
    }
}
