package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate21Test {

    @Test
    void identifyTimelinePatterns_emptyYieldsNoPatterns_nonEmptyYieldsPattern() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        List<String> emptyResult = service.identifyTimelinePatterns(Collections.emptyList());
        assertTrue(emptyResult.isEmpty());

        TimelineDataPoint event = new TimelineDataPoint(
                LocalDateTime.of(2026, 1, 1, 10, 0),
                "EVENT",
                "Headache",
                null,
                null,
                MedicalEventSeverity.MILD,
                null);

        List<String> result = service.identifyTimelinePatterns(Collections.singletonList(event));

        assertEquals(1, result.size());
        assertEquals("High event frequency relative to medication dosages", result.get(0));
    }
}
