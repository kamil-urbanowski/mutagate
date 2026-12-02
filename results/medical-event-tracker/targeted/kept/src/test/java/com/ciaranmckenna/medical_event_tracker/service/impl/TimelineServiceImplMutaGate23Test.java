package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate23Test {

    private TimelineDataPoint point(String type) {
        return new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 10, 0),
                type,
                "desc",
                null,
                null,
                null,
                null
        );
    }

    @Test
    void identifyTimelinePatterns_dosageConditionBranch() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        // 0 events, 3 dosages: second condition true -> pattern expected
        List<TimelineDataPoint> dosageHeavy = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            dosageHeavy.add(point("DOSAGE"));
        }
        List<String> heavy = service.identifyTimelinePatterns(dosageHeavy);
        assertEquals(List.of("Consistent medication administration with low event frequency"), heavy);

        // 1 event, 1 dosage: neither condition true -> no patterns
        List<TimelineDataPoint> balanced = new ArrayList<>();
        balanced.add(point("EVENT"));
        balanced.add(point("DOSAGE"));
        List<String> none = service.identifyTimelinePatterns(balanced);
        assertTrue(none.isEmpty());
    }
}
