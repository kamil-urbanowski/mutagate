package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate2Test {

    @Test
    void calculateTimelineStatistics_timeSpanOnlyPresentForNonEmptyList() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        TimelineDataPoint first = new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 10, 0), "EVENT", "first", null, null, null, null);
        TimelineDataPoint last = new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 4, 10, 0), "DOSAGE", "last", null, "mg", null, null);

        Map<String, Object> stats = service.calculateTimelineStatistics(List.of(first, last));

        assertTrue(stats.containsKey("timeSpanDays"));
        assertEquals(3L, stats.get("timeSpanDays"));
        assertEquals(2, stats.get("totalDataPoints"));

        Map<String, Object> emptyStats = service.calculateTimelineStatistics(List.of());

        assertFalse(emptyStats.containsKey("timeSpanDays"));
        assertEquals(0, emptyStats.get("totalDataPoints"));
    }
}
