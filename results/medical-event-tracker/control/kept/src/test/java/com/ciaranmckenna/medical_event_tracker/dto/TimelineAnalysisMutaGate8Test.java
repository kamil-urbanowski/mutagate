package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineAnalysisMutaGate8Test {

    @Test
    void hasData_reflectsNullEmptyAndPopulatedDataPoints() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.now().minusDays(7);
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime generatedAt = LocalDateTime.now();

        TimelineAnalysis nullPoints = new TimelineAnalysis(patientId, start, end, null, generatedAt);
        TimelineAnalysis emptyPoints = new TimelineAnalysis(patientId, start, end, List.of(), generatedAt);
        TimelineAnalysis singlePoint = new TimelineAnalysis(
                patientId,
                start,
                end,
                List.of(new TimelineDataPoint(
                        LocalDateTime.now().minusDays(1),
                        "DOSAGE",
                        "Morning dose",
                        new BigDecimal("500"),
                        "mg",
                        MedicalEventSeverity.MILD,
                        null)),
                generatedAt);

        assertFalse(nullPoints.hasData());
        assertFalse(emptyPoints.hasData());
        assertTrue(singlePoint.hasData());
    }
}
