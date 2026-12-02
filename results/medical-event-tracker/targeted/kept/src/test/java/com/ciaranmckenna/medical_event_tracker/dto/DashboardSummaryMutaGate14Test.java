package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardSummaryMutaGate14Test {

    @Test
    void getMostCommonEventCategory_returnsCategoryWithHighestCount() {
        DashboardSummary summary = new DashboardSummary(
                UUID.randomUUID(),
                30L,
                10L,
                Map.of(
                        MedicalEventCategory.SYMPTOM, 5L,
                        MedicalEventCategory.EMERGENCY, 20L,
                        MedicalEventCategory.TEST, 5L
                ),
                Map.of(),
                3L,
                LocalDateTime.now()
        );

        assertEquals(MedicalEventCategory.EMERGENCY, summary.getMostCommonEventCategory());
    }
}
