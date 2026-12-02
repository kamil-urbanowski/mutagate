package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardSummaryMutaGate16Test {

    @Test
    void getMostCommonEventSeverity_handlesPopulatedEmptyAndNullMaps() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        DashboardSummary populated = new DashboardSummary(
                patientId,
                20L,
                5L,
                Map.of(),
                Map.of(
                        MedicalEventSeverity.MILD, 3L,
                        MedicalEventSeverity.MODERATE, 5L,
                        MedicalEventSeverity.SEVERE, 12L
                ),
                2L,
                now
        );
        assertEquals(MedicalEventSeverity.SEVERE, populated.getMostCommonEventSeverity());

        DashboardSummary empty = new DashboardSummary(
                patientId, 0L, 0L, Map.of(), Map.of(), 0L, now);
        assertNull(empty.getMostCommonEventSeverity());

        DashboardSummary nullMap = new DashboardSummary(
                patientId, 0L, 0L, Map.of(), null, 0L, now);
        assertNull(nullMap.getMostCommonEventSeverity());
    }
}
