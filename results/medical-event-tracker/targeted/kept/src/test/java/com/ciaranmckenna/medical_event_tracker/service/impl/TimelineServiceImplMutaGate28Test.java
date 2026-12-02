package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate28Test {

    @Test
    void calculateTimelineStatistics_countsDosagesAndEventsSeparately() {
        TimelineServiceImpl service = new TimelineServiceImpl(null, null);

        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 10, 0);
        TimelineDataPoint event = new TimelineDataPoint(
                base, "EVENT", "Headache", null, null, null, null);
        TimelineDataPoint dosage1 = new TimelineDataPoint(
                base.plusHours(1), "DOSAGE", "Medication Administration",
                new BigDecimal("500"), "mg", null, null);
        TimelineDataPoint dosage2 = new TimelineDataPoint(
                base.plusHours(2), "DOSAGE", "Medication Administration",
                new BigDecimal("250"), "mg", null, null);

        Map<String, Object> stats = service.calculateTimelineStatistics(
                List.of(event, dosage1, dosage2));

        assertEquals(3, stats.get("totalDataPoints"));
        assertEquals(1L, stats.get("medicalEvents"));
        assertEquals(2L, stats.get("medicationDosages"));
    }
}
