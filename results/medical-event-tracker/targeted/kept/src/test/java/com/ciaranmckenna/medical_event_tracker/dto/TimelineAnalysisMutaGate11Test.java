package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate11Test {

    @Test
    void chronologicalDataPointsAreSortedByTimestamp() {
        LocalDateTime base = LocalDateTime.of(2024, 1, 10, 12, 0);
        TimelineDataPoint late = new TimelineDataPoint(base.plusHours(5), "EVENT", "late", null, null, MedicalEventSeverity.MILD, null);
        TimelineDataPoint early = new TimelineDataPoint(base.minusHours(5), "DOSAGE", "early", null, null, null, null);
        TimelineDataPoint middle = new TimelineDataPoint(base, "EVENT", "middle", null, null, MedicalEventSeverity.MILD, null);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                base.minusDays(1),
                base.plusDays(1),
                List.of(late, early, middle),
                base
        );

        List<TimelineDataPoint> result = timeline.getChronologicalDataPoints();

        assertEquals(List.of(early, middle, late), result);
    }
}
