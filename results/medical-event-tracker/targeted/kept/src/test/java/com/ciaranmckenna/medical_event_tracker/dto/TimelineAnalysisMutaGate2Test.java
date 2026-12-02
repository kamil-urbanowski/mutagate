package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate2Test {

    @Test
    void getChronologicalDataPoints_returnsPointsSortedByTimestamp() {
        LocalDateTime base = LocalDateTime.of(2024, 1, 10, 12, 0);

        TimelineDataPoint latest = new TimelineDataPoint(
                base.plusHours(5), "EVENT", "Latest", null, null, MedicalEventSeverity.MILD, null);
        TimelineDataPoint earliest = new TimelineDataPoint(
                base.minusHours(5), "DOSAGE", "Earliest", new BigDecimal("500"), "mg", null, null);
        TimelineDataPoint middle = new TimelineDataPoint(
                base, "DOSAGE", "Middle", new BigDecimal("250"), "mg", null, null);

        TimelineAnalysis analysis = new TimelineAnalysis(
                UUID.randomUUID(),
                base.minusDays(1),
                base.plusDays(1),
                List.of(latest, earliest, middle),
                base);

        List<TimelineDataPoint> result = analysis.getChronologicalDataPoints();

        assertEquals(List.of(earliest, middle, latest), result);
    }
}
