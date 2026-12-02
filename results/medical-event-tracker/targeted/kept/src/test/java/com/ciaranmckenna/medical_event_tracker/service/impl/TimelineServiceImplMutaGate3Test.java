package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate3Test {

    @Test
    void calculateTimelineStatistics_returnsPopulatedStatistics() {
        TimelineServiceImpl service = new TimelineServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0);
        TimelineDataPoint event = new TimelineDataPoint(
                start, "EVENT", "Headache", null, null, null, null);
        TimelineDataPoint dosage1 = new TimelineDataPoint(
                start.plusDays(2), "DOSAGE", "Medication Administration",
                new BigDecimal("5"), "mg", null, null);
        TimelineDataPoint dosage2 = new TimelineDataPoint(
                start.plusDays(5), "DOSAGE", "Medication Administration",
                new BigDecimal("5"), "mg", null, null);

        Map<String, Object> stats = service.calculateTimelineStatistics(
                List.of(event, dosage1, dosage2));

        assertEquals(4, stats.size());
        assertEquals(3, stats.get("totalDataPoints"));
        assertEquals(1L, stats.get("medicalEvents"));
        assertEquals(2L, stats.get("medicationDosages"));
        assertEquals(5L, stats.get("timeSpanDays"));
    }
}
