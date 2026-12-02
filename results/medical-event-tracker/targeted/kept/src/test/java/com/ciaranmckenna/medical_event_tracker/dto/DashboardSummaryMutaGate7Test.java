package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate7Test {

    @Test
    void highSeverityPercentage_isMultipliedByOneHundred() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                10L,
                5L,
                Map.of(MedicalEventCategory.SYMPTOM, 10L),
                Map.of(
                        MedicalEventSeverity.MILD, 5L,
                        MedicalEventSeverity.SEVERE, 2L,
                        MedicalEventSeverity.CRITICAL, 3L
                ),
                1L,
                LocalDateTime.now()
        );

        assertEquals(50.0, summary.getHighSeverityEventPercentage(), 1e-9);
    }
}
