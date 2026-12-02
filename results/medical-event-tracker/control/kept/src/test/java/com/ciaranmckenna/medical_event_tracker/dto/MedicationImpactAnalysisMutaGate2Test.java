package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate2Test {

    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 0, 0);

    private MedicationImpactAnalysis build(LocalDateTime start, LocalDateTime end, Long totalDosages) {
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L));
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Med",
                start,
                end,
                totalDosages,
                2L,
                10.0,
                1L,
                1L,
                50.0,
                0.5,
                trends,
                START
        );
    }

    @Test
    void getAverageDosagesPerDay_coversDivisionTruncationAndGuards() {
        // Exact division
        assertEquals(2.5, build(START, START.plusDays(4), 10L).getAverageDosagesPerDay(), 1e-9);

        // Partial days are truncated: 3 days 23 hours counts as 3 days
        assertEquals(7.0 / 3.0,
                build(START, START.plusDays(3).plusHours(23), 7L).getAverageDosagesPerDay(), 1e-9);

        // Period shorter than a day -> zero days -> 0.0
        assertEquals(0.0, build(START, START.plusHours(12), 5L).getAverageDosagesPerDay(), 0.0);

        // Null total dosages -> 0.0
        assertEquals(0.0, build(START, START.plusDays(10), null).getAverageDosagesPerDay(), 0.0);

        // Null period boundaries -> 0.0
        assertEquals(0.0, build(null, START.plusDays(10), 5L).getAverageDosagesPerDay(), 0.0);
        assertEquals(0.0, build(START, null, 5L).getAverageDosagesPerDay(), 0.0);

        // Zero dosages over a non-zero period
        assertEquals(0.0, build(START, START.plusDays(5), 0L).getAverageDosagesPerDay(), 0.0);

        // End before start gives a negative day count, which is not guarded
        assertEquals(-2.0, build(START, START.minusDays(4), 8L).getAverageDosagesPerDay(), 1e-9);
    }
}
