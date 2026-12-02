package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

class TimelineAnalysisMutaGate10Test {

    @Test
    void hasData_returnsFalseWhenDataPointsEmpty() {
        LocalDateTime now = LocalDateTime.now();
        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                List.of(),
                now
        );

        assertFalse(timeline.hasData());
    }
}
