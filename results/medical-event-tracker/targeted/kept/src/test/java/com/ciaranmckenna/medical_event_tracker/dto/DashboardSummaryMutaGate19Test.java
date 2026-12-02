package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardSummaryMutaGate19Test {

    private DashboardSummary summary(long total, long recent) {
        return new DashboardSummary(
                UUID.randomUUID(),
                total,
                0L,
                Map.<MedicalEventCategory, Long>of(),
                Map.<MedicalEventSeverity, Long>of(),
                recent,
                LocalDateTime.now()
        );
    }

    @Test
    void hasIncreasedRecentActivity_usesRatioNotProduct() {
        // ratio 0.1 <= 0.3 -> false (a product 1000 would wrongly be > 0.3)
        assertFalse(summary(100L, 10L).hasIncreasedRecentActivity());
        // ratio 0.5 > 0.3 -> true
        assertTrue(summary(10L, 5L).hasIncreasedRecentActivity());
    }
}
