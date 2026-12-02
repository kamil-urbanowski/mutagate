package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate18Test {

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
    void hasStrongCorrelation_dependsOnStrength() {
        assertTrue(create(0.7).hasStrongCorrelation());
        assertTrue(create(0.95).hasStrongCorrelation());
        assertFalse(create(0.69).hasStrongCorrelation());
        assertFalse(create(0.0).hasStrongCorrelation());
        assertFalse(create(null).hasStrongCorrelation());
    }
}
