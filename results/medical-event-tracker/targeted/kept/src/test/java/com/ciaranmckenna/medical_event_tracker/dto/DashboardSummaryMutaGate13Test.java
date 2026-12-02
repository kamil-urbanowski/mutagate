package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardSummaryMutaGate13Test {

    @Test
    void getMostCommonEventCategory_returnsHighestCountCategoryAndNullWhenNoData() {
        UUID patientId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        DashboardSummary withData = new DashboardSummary(
                patientId,
                30L,
                10L,
                Map.of(
                        MedicalEventCategory.SYMPTOM, 20L,
                        MedicalEventCategory.MEDICATION, 7L,
                        MedicalEventCategory.EMERGENCY, 3L
                ),
                Map.of(),
                5L,
                now
        );
        assertEquals(MedicalEventCategory.SYMPTOM, withData.getMostCommonEventCategory());

        DashboardSummary emptyMap = new DashboardSummary(
                patientId, 0L, 0L, Map.of(), Map.of(), 0L, now);
        assertNull(emptyMap.getMostCommonEventCategory());

        DashboardSummary nullMap = new DashboardSummary(
                patientId, 0L, 0L, null, Map.of(), 0L, now);
        assertNull(nullMap.getMostCommonEventCategory());
    }
}
