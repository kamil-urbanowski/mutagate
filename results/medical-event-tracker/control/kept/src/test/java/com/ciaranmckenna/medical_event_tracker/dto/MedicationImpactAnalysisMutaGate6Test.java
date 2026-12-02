package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate6Test {

    private MedicationImpactAnalysis build(LocalDateTime start, LocalDateTime end) {
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                start,
                end,
                10L,
                5L,
                50.0,
                2L,
                1L,
                60.0,
                0.5,
                Map.of("w", List.of(1L)),
                LocalDateTime.of(2024, 1, 1, 0, 0)
        );
    }

    @Test
    void getAnalysisPeriodDays_edgeCases() {
        LocalDateTime base = LocalDateTime.of(2024, 3, 1, 12, 0);

        // null start / null end -> 0
        assertEquals(0L, build(null, base).getAnalysisPeriodDays());
        assertEquals(0L, build(base, null).getAnalysisPeriodDays());
        assertEquals(0L, build(null, null).getAnalysisPeriodDays());

        // same instant -> 0
        assertEquals(0L, build(base, base).getAnalysisPeriodDays());

        // less than a full day truncates down
        assertEquals(0L, build(base, base.plusHours(23).plusMinutes(59)).getAnalysisPeriodDays());

        // exactly one day
        assertEquals(1L, build(base, base.plusDays(1)).getAnalysisPeriodDays());

        // partial days truncate
        assertEquals(1L, build(base, base.plusHours(47)).getAnalysisPeriodDays());
        assertEquals(2L, build(base, base.plusDays(2).plusSeconds(1)).getAnalysisPeriodDays());

        // multiple days
        assertEquals(30L, build(base, base.plusDays(30)).getAnalysisPeriodDays());

        // end before start -> negative days (truncated toward zero)
        assertEquals(-1L, build(base, base.minusDays(1)).getAnalysisPeriodDays());
        assertEquals(0L, build(base, base.minusHours(23)).getAnalysisPeriodDays());
        assertEquals(-2L, build(base, base.minusHours(49)).getAnalysisPeriodDays());
    }
}
