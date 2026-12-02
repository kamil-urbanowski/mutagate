package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate20Test {

    @Test
    void identifyTimelinePatterns_DosagesNotMoreThanDoubleEvents_NoDosagePattern() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        LocalDateTime now = LocalDateTime.now();
        List<TimelineDataPoint> points = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            points.add(new TimelineDataPoint(now.plusMinutes(i), "EVENT", "Event " + i,
                    null, null, null, null));
        }
        for (int i = 0; i < 3; i++) {
            points.add(new TimelineDataPoint(now.plusHours(1).plusMinutes(i), "DOSAGE",
                    "Medication Administration", new BigDecimal("5"), "mg", null, null));
        }

        // 2 events, 3 dosages: 2 > 4.5 is false, and 3 > 2*2 is false, so no pattern.
        // With eventCount / 2 the check would be 3 > 1, which would add a pattern.
        List<String> patterns = service.identifyTimelinePatterns(points);

        assertTrue(patterns.isEmpty());
    }
}
