package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate17Test {

    @Test
    void getMostCommonEventSeverity_returnsSeverityWithHighestCount() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                30L,
                10L,
                Map.of(),
                Map.of(
                        MedicalEventSeverity.MILD, 5L,
                        MedicalEventSeverity.MODERATE, 20L,
                        MedicalEventSeverity.SEVERE, 5L
                ),
                3L,
                LocalDateTime.now()
        );

        assertEquals(MedicalEventSeverity.MODERATE, summary.getMostCommonEventSeverity());
    }
}
