package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate24Test {

    private static final String DENSE = "Dense activity period with multiple data points";

    private List<TimelineDataPoint> buildPoints(int count) {
        List<TimelineDataPoint> points = new ArrayList<>();
        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 8, 0);
        for (int i = 0; i < count; i++) {
            points.add(new TimelineDataPoint(
                    base.plusHours(i),
                    "EVENT",
                    "Event " + i,
                    null,
                    null,
                    null,
                    null));
        }
        return points;
    }

    @Test
    void identifyTimelinePatterns_denseActivityOnlyReportedAboveTenPoints() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        List<String> withEleven = service.identifyTimelinePatterns(buildPoints(11));
        List<String> withTen = service.identifyTimelinePatterns(buildPoints(10));
        List<String> withThree = service.identifyTimelinePatterns(buildPoints(3));

        assertTrue(withEleven.contains(DENSE));
        assertFalse(withTen.contains(DENSE));
        assertFalse(withThree.contains(DENSE));
    }
}
