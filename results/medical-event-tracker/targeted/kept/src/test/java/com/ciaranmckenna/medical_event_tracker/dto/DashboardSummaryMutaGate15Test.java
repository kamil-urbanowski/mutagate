package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardSummaryMutaGate15Test {

    @Test
    void getMostCommonEventSeverity_returnsHighestCountAndNullWhenEmptyOrNull() {
        DashboardSummary populated = new DashboardSummary(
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
        assertEquals(MedicalEventSeverity.MODERATE, populated.getMostCommonEventSeverity());

        DashboardSummary empty = new DashboardSummary(
                UUID.randomUUID(), 0L, 0L, Map.of(), Map.of(), 0L, LocalDateTime.now());
        assertNull(empty.getMostCommonEventSeverity());

        DashboardSummary nullMap = new DashboardSummary(
                UUID.randomUUID(), 0L, 0L, Map.of(), null, 0L, LocalDateTime.now());
        assertNull(nullMap.getMostCommonEventSeverity());
    }
}
