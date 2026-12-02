package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationCorrelationAnalysisMutaGate1Test {

    private MedicationCorrelationAnalysis build(Map<MedicalEventCategory, Long> categories) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Med",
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
    void getMostCommonEventCategory_returnsCategoryWithHighestCount() {
        Map<MedicalEventCategory, Long> counts = new EnumMap<>(MedicalEventCategory.class);
        counts.put(MedicalEventCategory.SYMPTOM, 3L);
        counts.put(MedicalEventCategory.EMERGENCY, 9L);
        counts.put(MedicalEventCategory.ADVERSE_REACTION, 5L);
        counts.put(MedicalEventCategory.TEST, 1L);

        assertEquals(MedicalEventCategory.EMERGENCY, build(counts).getMostCommonEventCategory());

        assertNull(build(null).getMostCommonEventCategory());
        assertNull(build(Map.of()).getMostCommonEventCategory());

        assertEquals(MedicalEventCategory.TEST,
                build(Map.of(MedicalEventCategory.TEST, 4L)).getMostCommonEventCategory());
    }
}
