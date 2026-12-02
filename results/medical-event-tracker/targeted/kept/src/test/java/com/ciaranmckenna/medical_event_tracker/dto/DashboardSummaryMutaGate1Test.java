package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate1Test {

    @Test
    void getAverageDosagesPerDay_dividesTotalDosagesByThirty() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                10L,
                45L,
                Map.<MedicalEventCategory, Long>of(),
                Map.<MedicalEventSeverity, Long>of(),
                2L,
                LocalDateTime.now()
        );

        assertEquals(1.5, summary.getAverageDosagesPerDay(), 1e-9);
    }
}
