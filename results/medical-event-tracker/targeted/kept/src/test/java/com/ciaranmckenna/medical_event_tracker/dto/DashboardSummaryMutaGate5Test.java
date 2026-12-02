package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate5Test {

    @Test
    void highSeverityPercentage_sumsSevereAndCriticalEvents() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                100L,
                10L,
                Map.of(MedicalEventCategory.SYMPTOM, 100L),
                Map.of(
                        MedicalEventSeverity.MILD, 50L,
                        MedicalEventSeverity.SEVERE, 30L,
                        MedicalEventSeverity.CRITICAL, 20L
                ),
                10L,
                LocalDateTime.now()
        );

        assertEquals(50.0, summary.getHighSeverityEventPercentage(), 0.0001);
    }
}
