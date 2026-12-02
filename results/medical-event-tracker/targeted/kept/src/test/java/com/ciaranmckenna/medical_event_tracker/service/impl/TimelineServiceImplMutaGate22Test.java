package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate22Test {

    @Test
    void identifyTimelinePatterns_eventsOnly_reportsHighEventFrequency() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 8, 0);
        List<TimelineDataPoint> dataPoints = List.of(
                new TimelineDataPoint(base, "EVENT", "Event 1", null, null, null, null),
                new TimelineDataPoint(base.plusHours(1), "EVENT", "Event 2", null, null, null, null),
                new TimelineDataPoint(base.plusHours(2), "EVENT", "Event 3", null, null, null, null)
        );

        List<String> patterns = service.identifyTimelinePatterns(dataPoints);

        assertEquals(List.of("High event frequency relative to medication dosages"), patterns);
    }
}
