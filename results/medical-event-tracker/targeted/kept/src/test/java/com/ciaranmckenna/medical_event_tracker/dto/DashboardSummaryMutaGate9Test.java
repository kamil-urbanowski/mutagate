package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate9Test {

    @Test
    void highSeverityPercentage_handlesGuardConditionsAndNormalCalculation() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        // Normal case: guard must not trigger; (2 + 3) / 10 * 100 = 50.0
        DashboardSummary normal = new DashboardSummary(
                patientId,
                10L,
                0L,
                Map.of(),
                Map.of(
                        MedicalEventSeverity.MILD, 5L,
                        MedicalEventSeverity.SEVERE, 2L,
                        MedicalEventSeverity.CRITICAL, 3L
                ),
                0L,
                now
        );
        assertEquals(50.0, normal.getHighSeverityEventPercentage(), 0.0001);

        // Zero total events: guard must return 0.0
        DashboardSummary zeroTotal = new DashboardSummary(
                patientId,
                0L,
                0L,
                Map.of(),
                Map.of(MedicalEventSeverity.SEVERE, 2L),
                0L,
                now
        );
        assertEquals(0.0, zeroTotal.getHighSeverityEventPercentage(), 0.0001);

        // Null severity map: guard must return 0.0
        DashboardSummary nullSeverity = new DashboardSummary(
                patientId,
                10L,
                0L,
                Map.of(),
                null,
                0L,
                now
        );
        assertEquals(0.0, nullSeverity.getHighSeverityEventPercentage(), 0.0001);

        // Null total events: guard must return 0.0
        DashboardSummary nullTotal = new DashboardSummary(
                patientId,
                null,
                0L,
                Map.of(),
                Map.of(MedicalEventSeverity.SEVERE, 2L),
                0L,
                now
        );
        assertEquals(0.0, nullTotal.getHighSeverityEventPercentage(), 0.0001);
    }
}
