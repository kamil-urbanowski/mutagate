package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate6Test {

    @Test
    void highSeverityEventPercentage_isComputedAsRatioOfTotalTimesHundred() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                200L,
                10L,
                Map.of(MedicalEventCategory.SYMPTOM, 200L),
                Map.of(
                        MedicalEventSeverity.MILD, 100L,
                        MedicalEventSeverity.MODERATE, 80L,
                        MedicalEventSeverity.SEVERE, 10L,
                        MedicalEventSeverity.CRITICAL, 10L
                ),
                20L,
                LocalDateTime.now()
        );

        assertEquals(10.0, summary.getHighSeverityEventPercentage(), 0.0001);
    }
}
