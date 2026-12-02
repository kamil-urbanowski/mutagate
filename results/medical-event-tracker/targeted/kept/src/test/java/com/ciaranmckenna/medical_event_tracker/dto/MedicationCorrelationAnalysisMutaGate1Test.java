package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationCorrelationAnalysisMutaGate1Test {

    private MedicationCorrelationAnalysis build(Map<MedicalEventCategory, Long> categories) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                5L,
                50.0,
                0.5,
                categories,
                Map.of(MedicalEventSeverity.MILD, 1L),
                LocalDateTime.now()
        );
    }

    @Test
    void getMostCommonEventCategory_returnsCategoryWithHighestCount_andNullWhenAbsentOrEmpty() {
        MedicationCorrelationAnalysis populated = build(Map.of(
                MedicalEventCategory.SYMPTOM, 2L,
                MedicalEventCategory.ADVERSE_REACTION, 7L,
                MedicalEventCategory.TEST, 1L
        ));
        assertEquals(MedicalEventCategory.ADVERSE_REACTION, populated.getMostCommonEventCategory());

        assertNull(build(Map.of()).getMostCommonEventCategory());
        assertNull(build(null).getMostCommonEventCategory());
    }
}
