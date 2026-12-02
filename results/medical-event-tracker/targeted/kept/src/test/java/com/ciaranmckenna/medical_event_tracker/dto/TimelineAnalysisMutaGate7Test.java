package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineAnalysisMutaGate7Test {

    @Test
    void getTotalEvents_countsOnlyMedicalEventPoints() {
        LocalDateTime now = LocalDateTime.now();

        List<TimelineDataPoint> dataPoints = List.of(
                new TimelineDataPoint(now.minusHours(4), "EVENT", "Mild headache",
                        new BigDecimal("0"), null, MedicalEventSeverity.MILD, new BigDecimal("23.0")),
                new TimelineDataPoint(now.minusHours(8), "EVENT", "Nausea",
                        new BigDecimal("0"), null, MedicalEventSeverity.MODERATE, new BigDecimal("23.5")),
                new TimelineDataPoint(now.minusHours(6), "DOSAGE", "500mg medication",
                        new BigDecimal("500"), "mg", null, null)
        );

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(7),
                now,
                dataPoints,
                now
        );

        assertEquals(2L, timeline.getTotalEvents());
    }
}
