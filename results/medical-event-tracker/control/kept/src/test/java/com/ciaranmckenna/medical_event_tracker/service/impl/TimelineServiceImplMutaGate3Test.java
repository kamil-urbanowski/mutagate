package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate3Test {

    private static final String HIGH_EVENTS = "High event frequency relative to medication dosages";
    private static final String CONSISTENT_DOSAGES = "Consistent medication administration with low event frequency";
    private static final String DENSE = "Dense activity period with multiple data points";

    private final TimelineServiceImpl service = new TimelineServiceImpl(null, null);

    private List<TimelineDataPoint> points(int events, int dosages) {
        List<TimelineDataPoint> list = new ArrayList<>();
        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 0, 0);
        int i = 0;
        for (int e = 0; e < events; e++) {
            list.add(new TimelineDataPoint(base.plusHours(i++), "EVENT", "e", null, null, null, null));
        }
        for (int d = 0; d < dosages; d++) {
            list.add(new TimelineDataPoint(base.plusHours(i++), "DOSAGE", "d", null, null, null, null));
        }
        return list;
    }

    @Test
    void identifyTimelinePatterns_boundaryConditions() {
        // empty input
        assertTrue(service.identifyTimelinePatterns(new ArrayList<>()).isEmpty());

        // events == 1.5 * dosages: not strictly greater, no pattern
        assertTrue(service.identifyTimelinePatterns(points(3, 2)).isEmpty());

        // events just above 1.5 * dosages
        assertEquals(List.of(HIGH_EVENTS), service.identifyTimelinePatterns(points(4, 2)));

        // events only
        assertEquals(List.of(HIGH_EVENTS), service.identifyTimelinePatterns(points(1, 0)));

        // dosages == 2 * events: not strictly greater, no pattern
        assertTrue(service.identifyTimelinePatterns(points(2, 4)).isEmpty());

        // dosages just above 2 * events
        assertEquals(List.of(CONSISTENT_DOSAGES), service.identifyTimelinePatterns(points(2, 5)));

        // dosages only
        assertEquals(List.of(CONSISTENT_DOSAGES), service.identifyTimelinePatterns(points(0, 1)));

        // exactly 10 points: no dense pattern (and balanced counts)
        assertTrue(service.identifyTimelinePatterns(points(5, 5)).isEmpty());

        // 11 points balanced-ish: dense pattern only
        assertEquals(List.of(DENSE), service.identifyTimelinePatterns(points(6, 5)));

        // 11 events: both patterns, in order
        assertEquals(List.of(HIGH_EVENTS, DENSE), service.identifyTimelinePatterns(points(11, 0)));

        // 11 dosages: both patterns, in order
        assertEquals(List.of(CONSISTENT_DOSAGES, DENSE), service.identifyTimelinePatterns(points(0, 11)));

        // unknown event types count toward size but not toward either count
        List<TimelineDataPoint> other = new ArrayList<>();
        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 0, 0);
        for (int i = 0; i < 11; i++) {
            other.add(new TimelineDataPoint(base.plusHours(i), "OTHER", "x", null, null, null, null));
        }
        assertEquals(List.of(DENSE), service.identifyTimelinePatterns(other));
    }
}
