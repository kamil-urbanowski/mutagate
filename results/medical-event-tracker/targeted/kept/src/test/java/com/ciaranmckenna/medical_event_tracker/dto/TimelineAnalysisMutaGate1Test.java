package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate1Test {

    @Test
    void getAnalysisPeriodDays_returnsNumberOfDaysBetweenStartAndEnd() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 11, 12, 0);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                start,
                end,
                List.of(),
                LocalDateTime.of(2024, 1, 12, 0, 0)
        );

        assertEquals(10L, timeline.getAnalysisPeriodDays());
    }
}
