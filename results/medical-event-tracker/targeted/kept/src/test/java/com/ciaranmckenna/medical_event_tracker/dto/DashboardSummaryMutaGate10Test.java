package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate10Test {

    @Test
    void highSeverityPercentage_coversGuardConditions() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        Map<MedicalEventCategory, Long> categories = Map.of();

        // Normal case: (2 severe + 3 critical) / 10 * 100 = 50.0
        DashboardSummary normal = new DashboardSummary(
                patientId, 10L, 0L, categories,
                Map.of(MedicalEventSeverity.SEVERE, 2L,
                        MedicalEventSeverity.CRITICAL, 3L,
                        MedicalEventSeverity.MILD, 5L),
                0L, now);
        assertEquals(50.0, normal.getHighSeverityEventPercentage(), 0.0001);

        // Null severity map -> 0.0
        DashboardSummary nullMap = new DashboardSummary(
                patientId, 10L, 0L, categories, null, 0L, now);
        assertEquals(0.0, nullMap.getHighSeverityEventPercentage(), 0.0);

        // Null total events with a populated map -> 0.0
        DashboardSummary nullTotal = new DashboardSummary(
                patientId, null, 0L, categories,
                Map.of(MedicalEventSeverity.SEVERE, 2L),
                0L, now);
        assertEquals(0.0, nullTotal.getHighSeverityEventPercentage(), 0.0);

        // Zero total events with a populated map -> 0.0 (not NaN/Infinity)
        DashboardSummary zeroTotal = new DashboardSummary(
                patientId, 0L, 0L, categories,
                Map.of(MedicalEventSeverity.SEVERE, 2L),
                0L, now);
        assertEquals(0.0, zeroTotal.getHighSeverityEventPercentage(), 0.0);
    }
}
