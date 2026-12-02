package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate5Test {

    private DashboardSummary summaryWithTotalEvents(Long totalEvents) {
        return new DashboardSummary(
                UUID.randomUUID(),
                totalEvents,
                0L,
                Map.of(),
                Map.of(),
                0L,
                LocalDateTime.now()
        );
    }

    @Test
    void getAverageEventsPerDay_dividesTotalEventsByThirty() {
        assertEquals(5.0, summaryWithTotalEvents(150L).getAverageEventsPerDay(), 1e-9);
        assertEquals(0.0, summaryWithTotalEvents(0L).getAverageEventsPerDay(), 1e-9);
        assertEquals(1.0 / 30.0, summaryWithTotalEvents(1L).getAverageEventsPerDay(), 1e-9);
        assertEquals(0.5, summaryWithTotalEvents(15L).getAverageEventsPerDay(), 1e-9);
        assertEquals(0.0, summaryWithTotalEvents(null).getAverageEventsPerDay(), 1e-9);
    }
}
