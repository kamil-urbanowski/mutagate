package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate16Test {

    @Test
    void identifyTimelinePatterns_eventCountExactlyOnePointFiveTimesDosages_addsNoPattern() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 10, 0);
        List<TimelineDataPoint> points = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            points.add(new TimelineDataPoint(base.plusHours(i), "EVENT", "Event " + i,
                    null, null, MedicalEventSeverity.MILD, null));
        }
        for (int i = 0; i < 2; i++) {
            points.add(new TimelineDataPoint(base.plusDays(1).plusHours(i), "DOSAGE",
                    "Medication Administration", new BigDecimal("5"), "mg", null, null));
        }

        // 3 events vs 2 dosages: 3 > 3.0 is false, and 2 > 6 is false, so no patterns.
        List<String> patterns = service.identifyTimelinePatterns(points);

        assertTrue(patterns.isEmpty(), "Expected no patterns but got: " + patterns);
    }
}
