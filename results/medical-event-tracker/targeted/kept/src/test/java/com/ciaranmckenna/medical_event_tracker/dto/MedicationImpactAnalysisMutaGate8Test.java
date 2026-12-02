package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate8Test {

    private MedicationImpactAnalysis build(LocalDateTime start, LocalDateTime end) {
        Map<String, List<Long>> trends = Map.of("week1", List.of(1L));
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                start,
                end,
                20L,
                5L,
                25.0,
                2L,
                1L,
                60.0,
                0.75,
                trends,
                LocalDateTime.of(2024, 2, 1, 0, 0)
        );
    }

    @Test
    void getAnalysisPeriodDays_handlesNullAndNonNullBounds() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 11, 0, 0);

        assertEquals(10L, build(start, end).getAnalysisPeriodDays());
        assertEquals(0L, build(null, end).getAnalysisPeriodDays());
        assertEquals(0L, build(start, null).getAnalysisPeriodDays());
        assertEquals(0L, build(null, null).getAnalysisPeriodDays());
    }
}
