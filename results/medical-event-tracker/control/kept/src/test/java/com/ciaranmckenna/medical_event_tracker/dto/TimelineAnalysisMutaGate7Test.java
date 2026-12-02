package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate7Test {

    private TimelineAnalysis build(LocalDateTime start, LocalDateTime end) {
        return new TimelineAnalysis(UUID.randomUUID(), start, end, List.of(), LocalDateTime.of(2024, 1, 1, 0, 0));
    }

    @Test
    void getAnalysisPeriodDays_truncatesPartialDaysAndHandlesEdgeCases() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 12, 0);

        // exact whole days
        assertEquals(7, build(start, start.plusDays(7)).getAnalysisPeriodDays());

        // partial day is truncated, not rounded
        assertEquals(1, build(start, start.plusDays(1).plusHours(23).plusMinutes(59)).getAnalysisPeriodDays());

        // less than a day yields zero
        assertEquals(0, build(start, start.plusHours(23)).getAnalysisPeriodDays());

        // same instant yields zero
        assertEquals(0, build(start, start).getAnalysisPeriodDays());

        // end before start yields negative days, truncated toward zero
        assertEquals(-3, build(start, start.minusDays(3)).getAnalysisPeriodDays());
        assertEquals(-2, build(start, start.minusDays(2).minusHours(23)).getAnalysisPeriodDays());

        // spans a leap day
        assertEquals(366, build(LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2025, 1, 1, 0, 0)).getAnalysisPeriodDays());
    }
}
