package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate17Test {

    @Test
    void identifyTimelinePatterns_DosageCountExactlyTwiceEventCount_AddsNoPattern() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);
        LocalDateTime now = LocalDateTime.now();

        // 1 event, 2 dosages: dosageCount == eventCount * 2 (boundary), and
        // eventCount (1) is not > dosageCount * 1.5 (3.0)
        List<TimelineDataPoint> dataPoints = List.of(
                new TimelineDataPoint(now.minusHours(3), "EVENT", "Event", null, null, null, null),
                new TimelineDataPoint(now.minusHours(2), "DOSAGE", "Medication Administration",
                        new java.math.BigDecimal("5"), "mg", null, null),
                new TimelineDataPoint(now.minusHours(1), "DOSAGE", "Medication Administration",
                        new java.math.BigDecimal("5"), "mg", null, null)
        );

        List<String> patterns = service.identifyTimelinePatterns(dataPoints);

        assertTrue(patterns.isEmpty(), "Expected no patterns at the exact boundary but got: " + patterns);
    }
}
