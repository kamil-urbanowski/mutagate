package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.TimelineDataPoint;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimelineServiceImplMutaGate26Test {

    @Test
    void identifyTimelinePatterns_returnsPatternsForEventHeavyDenseData() {
        TimelineServiceImpl service = new TimelineServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        List<TimelineDataPoint> points = new ArrayList<>();
        LocalDateTime base = LocalDateTime.of(2024, 1, 1, 8, 0);
        for (int i = 0; i < 11; i++) {
            points.add(new TimelineDataPoint(
                    base.plusHours(i), "EVENT", "Event " + i, null, null, null, null));
        }

        List<String> patterns = service.identifyTimelinePatterns(points);

        assertEquals(List.of(
                "High event frequency relative to medication dosages",
                "Dense activity period with multiple data points"), patterns);
    }
}
