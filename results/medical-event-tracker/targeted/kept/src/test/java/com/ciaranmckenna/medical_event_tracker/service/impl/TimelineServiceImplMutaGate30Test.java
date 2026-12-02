package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate30Test {

    @Test
    void identifyTimelinePatterns_singleEventAndNoDosages_reportsHighEventFrequency() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        TimelineDataPoint event = new TimelineDataPoint(
                LocalDateTime.of(2024, 1, 1, 10, 0),
                "EVENT",
                "Headache",
                null,
                null,
                MedicalEventSeverity.MILD,
                null
        );

        List<String> patterns = service.identifyTimelinePatterns(List.of(event));

        assertEquals(List.of("High event frequency relative to medication dosages"), patterns);
    }
}
