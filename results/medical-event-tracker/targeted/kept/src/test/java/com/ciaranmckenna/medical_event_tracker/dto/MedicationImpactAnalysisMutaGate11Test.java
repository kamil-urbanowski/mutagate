package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate11Test {

    private MedicationImpactAnalysis build(LocalDateTime start, LocalDateTime end, Long totalDosages) {
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                start,
                end,
                totalDosages,
                5L,
                10.0,
                2L,
                1L,
                50.0,
                0.5,
                Map.of("week1", List.of(1L, 2L)),
                LocalDateTime.of(2024, 3, 1, 0, 0)
        );
    }

    @Test
    void getAverageDosagesPerDay_coversAllBranches() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);

        // Normal case: positive period and non-null dosages
        assertEquals(2.0, build(start, start.plusDays(30), 60L).getAverageDosagesPerDay(), 0.0001);

        // Zero-day period with non-null dosages returns 0.0
        assertEquals(0.0, build(start, start, 10L).getAverageDosagesPerDay(), 0.0);

        // Null dosages with positive period returns 0.0
        assertEquals(0.0, build(start, start.plusDays(10), null).getAverageDosagesPerDay(), 0.0);
    }
}
