package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineAnalysisMutaGate9Test {

    @Test
    void hasData_reflectsNullEmptyAndPopulatedLists() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.now().minusDays(7);
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime generatedAt = LocalDateTime.now();

        TimelineDataPoint point = new TimelineDataPoint(
                end.minusHours(1),
                "DOSAGE",
                "Morning dose",
                new BigDecimal("500"),
                "mg",
                MedicalEventSeverity.MILD,
                null
        );

        TimelineAnalysis populated = new TimelineAnalysis(patientId, start, end, List.of(point), generatedAt);
        TimelineAnalysis empty = new TimelineAnalysis(patientId, start, end, List.of(), generatedAt);
        TimelineAnalysis nullList = new TimelineAnalysis(patientId, start, end, null, generatedAt);

        assertTrue(populated.hasData());
        assertFalse(empty.hasData());
        assertFalse(nullList.hasData());
    }
}
