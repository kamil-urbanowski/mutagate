package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate8Test {

    @Test
    void highSeverityPercentage_coversGuardAndNormalCalculation() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        Map<MedicalEventCategory, Long> categories = Map.of();

        // Normal case: guard must not trigger, result is computed
        DashboardSummary normal = new DashboardSummary(
                patientId, 10L, 0L, categories,
                Map.of(MedicalEventSeverity.MILD, 7L,
                        MedicalEventSeverity.SEVERE, 2L,
                        MedicalEventSeverity.CRITICAL, 1L),
                0L, now);
        assertEquals(30.0, normal.getHighSeverityEventPercentage(), 0.0001);

        // Null severity map: guard must trigger
        DashboardSummary nullSeverity = new DashboardSummary(
                patientId, 10L, 0L, categories, null, 0L, now);
        assertEquals(0.0, nullSeverity.getHighSeverityEventPercentage(), 0.0);

        // Null total events: guard must trigger
        DashboardSummary nullTotal = new DashboardSummary(
                patientId, null, 0L, categories,
                Map.of(MedicalEventSeverity.SEVERE, 2L), 0L, now);
        assertEquals(0.0, nullTotal.getHighSeverityEventPercentage(), 0.0);

        // Zero total events: guard must trigger (avoids NaN)
        DashboardSummary zeroTotal = new DashboardSummary(
                patientId, 0L, 0L, categories,
                Map.of(MedicalEventSeverity.SEVERE, 2L), 0L, now);
        assertEquals(0.0, zeroTotal.getHighSeverityEventPercentage(), 0.0);
    }
}
