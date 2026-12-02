package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate18Test {

    private static List<TimelineDataPoint> buildPoints(int events, int dosages) {
        List<TimelineDataPoint> points = new ArrayList<>();
        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 8, 0);
        int i = 0;
        for (int e = 0; e < events; e++) {
            points.add(new TimelineDataPoint(base.plusHours(i++), "EVENT", "Event " + e,
                    null, null, null, null));
        }
        for (int d = 0; d < dosages; d++) {
            points.add(new TimelineDataPoint(base.plusHours(i++), "DOSAGE", "Medication Administration",
                    null, "mg", null, null));
        }
        return points;
    }

    @Test
    void denseActivityPatternOnlyAppearsAboveTenDataPoints() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        // Exactly 10 points: balanced so that no other pattern triggers
        List<String> atBoundary = service.identifyTimelinePatterns(buildPoints(5, 5));
        assertTrue(atBoundary.isEmpty(), "Exactly 10 data points must not be flagged as dense");

        // 11 points: balanced so that only the dense pattern triggers
        List<String> aboveBoundary = service.identifyTimelinePatterns(buildPoints(6, 5));
        assertEquals(List.of("Dense activity period with multiple data points"), aboveBoundary);
    }
}
