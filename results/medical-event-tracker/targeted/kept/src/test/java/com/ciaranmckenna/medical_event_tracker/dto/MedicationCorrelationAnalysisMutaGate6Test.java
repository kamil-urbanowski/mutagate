package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationCorrelationAnalysisMutaGate6Test {

    @Test
    void getMostCommonEventSeverity_returnsSeverityWithHighestCount() {
        MedicationCorrelationAnalysis analysis = new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                6L,
                60.0,
                0.5,
                Map.of(),
                Map.of(
                        MedicalEventSeverity.MILD, 1L,
                        MedicalEventSeverity.SEVERE, 5L,
                        MedicalEventSeverity.MODERATE, 2L
                ),
                LocalDateTime.now()
        );

        assertEquals(MedicalEventSeverity.SEVERE, analysis.getMostCommonEventSeverity());
    }
}
