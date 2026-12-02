package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationCorrelationAnalysisMutaGate3Test {

    @Test
    void getMostCommonEventCategory_returnsCategoryWithHighestCount() {
        MedicationCorrelationAnalysis analysis = new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                9L,
                90.0,
                0.5,
                Map.of(
                        MedicalEventCategory.SYMPTOM, 2L,
                        MedicalEventCategory.ADVERSE_REACTION, 7L
                ),
                Map.of(MedicalEventSeverity.MILD, 9L),
                LocalDateTime.now()
        );

        assertEquals(MedicalEventCategory.ADVERSE_REACTION, analysis.getMostCommonEventCategory());
    }
}
