package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate29Test {

    @Test
    void identifyTimelinePatterns_onlyEvents_reportsHighEventFrequency() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 10, 0);
        List<TimelineDataPoint> dataPoints = List.of(
                new TimelineDataPoint(now, "EVENT", "First", null, null,
                        MedicalEventSeverity.MILD, null),
                new TimelineDataPoint(now.plusHours(1), "EVENT", "Second", null, null,
                        MedicalEventSeverity.MODERATE, null)
        );

        List<String> patterns = service.identifyTimelinePatterns(dataPoints);

        assertEquals(List.of("High event frequency relative to medication dosages"), patterns);
    }
}
