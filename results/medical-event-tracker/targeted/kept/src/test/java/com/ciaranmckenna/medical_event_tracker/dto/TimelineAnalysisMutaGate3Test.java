package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TimelineAnalysisMutaGate3Test {

    @Test
    void getDosagePoints_returnsOnlyDosageDataPoints() {
        LocalDateTime now = LocalDateTime.now();

        TimelineDataPoint dose1 = new TimelineDataPoint(
                now.minusHours(5), "DOSAGE", "Morning dose",
                new BigDecimal("500"), "mg", null, null);
        TimelineDataPoint event = new TimelineDataPoint(
                now.minusHours(3), "EVENT", "Headache",
                null, null, MedicalEventSeverity.MILD, new BigDecimal("23.0"));
        TimelineDataPoint dose2 = new TimelineDataPoint(
                now.minusHours(1), "DOSAGE", "Evening dose",
                new BigDecimal("250"), "mg", null, null);

        TimelineAnalysis timeline = new TimelineAnalysis(
                UUID.randomUUID(),
                now.minusDays(1),
                now,
                List.of(dose1, event, dose2),
                now);

        List<TimelineDataPoint> result = timeline.getDosagePoints();

        assertEquals(2, result.size());
        assertSame(dose1, result.get(0));
        assertSame(dose2, result.get(1));
        assertEquals(2L, timeline.getTotalDosages());
    }
}
