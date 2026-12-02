package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate12Test {

    private MedicationImpactAnalysis build(LocalDateTime start, LocalDateTime end, Long totalDosages) {
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L));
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
                trends,
                LocalDateTime.of(2024, 2, 1, 0, 0)
        );
    }

    @Test
    void getAverageDosagesPerDay_computesAverageAndHandlesZeroPeriodAndNullDosages() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = start.plusDays(10);

        // Non-zero period with dosages: must compute the actual average
        assertEquals(2.0, build(start, end, 20L).getAverageDosagesPerDay(), 0.0001);

        // Zero-day period: must return 0.0 rather than dividing by zero
        assertEquals(0.0, build(start, start, 20L).getAverageDosagesPerDay(), 0.0);

        // Null dosages with non-zero period: must return 0.0
        assertEquals(0.0, build(start, end, null).getAverageDosagesPerDay(), 0.0);
    }
}
