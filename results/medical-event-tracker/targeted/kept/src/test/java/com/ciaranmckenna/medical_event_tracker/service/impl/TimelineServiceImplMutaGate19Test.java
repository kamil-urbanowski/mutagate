package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineServiceImplMutaGate19Test {

    @Test
    void equalEventAndDosageCounts_doNotTriggerHighEventFrequencyPattern() {
        TimelineServiceImpl service = new TimelineServiceImpl(
                Mockito.mock(MedicalEventRepository.class),
                Mockito.mock(MedicationDosageRepository.class));

        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 10, 0);

        TimelineDataPoint event = new TimelineDataPoint(
                now, "EVENT", "Headache", null, null, MedicalEventSeverity.MILD, null);
        TimelineDataPoint dosage = new TimelineDataPoint(
                now.plusHours(1), "DOSAGE", "Medication Administration",
                new BigDecimal("10"), "mg", null, null);

        // eventCount = 1, dosageCount = 1:
        // original: 1 > 1.5 is false, and 1 > 2 is false, so no patterns.
        // mutated (division): 1 > 0.666 is true, so a pattern would be added.
        List<String> patterns = service.identifyTimelinePatterns(List.of(event, dosage));

        assertTrue(patterns.isEmpty(), "Expected no patterns but got: " + patterns);
    }
}
