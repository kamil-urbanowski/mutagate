package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate4Test {

    private MedicationCorrelationAnalysis create(Double strength) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
                10L,
                5L,
                50.0,
                strength,
                Map.<MedicalEventCategory, Long>of(),
                Map.<MedicalEventSeverity, Long>of(),
                LocalDateTime.now()
        );
    }

    @Test
    void hasStrongCorrelation_boundaryAndNull() {
        // exactly at threshold is strong
        assertTrue(create(0.7).hasStrongCorrelation());
        // just below threshold is not strong
        assertFalse(create(0.6999999).hasStrongCorrelation());
        // just above threshold is strong
        assertTrue(create(0.7000001).hasStrongCorrelation());
        // maximum value
        assertTrue(create(1.0).hasStrongCorrelation());
        // negative value
        assertFalse(create(-0.9).hasStrongCorrelation());
        // null strength is handled without exception
        assertFalse(create(null).hasStrongCorrelation());
    }
}
