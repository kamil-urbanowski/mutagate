package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate6Test {

    private DashboardSummary summaryWithDosages(Long totalDosages) {
        return new DashboardSummary(
                UUID.randomUUID(),
                100L,
                totalDosages,
                Map.of(),
                Map.of(),
                5L,
                LocalDateTime.now()
        );
    }

    @Test
    void getAverageDosagesPerDay_dividesTotalDosagesByThirty() {
        assertEquals(2.0, summaryWithDosages(60L).getAverageDosagesPerDay(), 1e-9);
        assertEquals(0.0, summaryWithDosages(0L).getAverageDosagesPerDay(), 1e-9);
        assertEquals(1.0 / 30.0, summaryWithDosages(1L).getAverageDosagesPerDay(), 1e-9);
        assertEquals(3.5, summaryWithDosages(105L).getAverageDosagesPerDay(), 1e-9);
        assertEquals(0.0, summaryWithDosages(null).getAverageDosagesPerDay(), 1e-9);
    }
}
