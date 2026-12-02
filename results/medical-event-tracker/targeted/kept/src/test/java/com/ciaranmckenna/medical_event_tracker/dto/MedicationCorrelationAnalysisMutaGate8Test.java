package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate8Test {

    private MedicationCorrelationAnalysis build(long totalEvents, Map<MedicalEventCategory, Long> categories) {
        return new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                10L,
                totalEvents,
                50.0,
                0.5,
                categories,
                Map.of(MedicalEventSeverity.MILD, totalEvents),
                LocalDateTime.now()
        );
    }

    @Test
    void hasConcerningAdverseReactions_usesRatioNotProduct() {
        // 1 / 10 = 0.1, not above 0.2 -> false (a product of 10 would wrongly be above 0.2)
        MedicationCorrelationAnalysis low = build(10L,
                Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L, MedicalEventCategory.SYMPTOM, 9L));
        assertFalse(low.hasConcerningAdverseReactions());

        // 3 / 10 = 0.3, above 0.2 -> true
        MedicationCorrelationAnalysis high = build(10L,
                Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L, MedicalEventCategory.SYMPTOM, 7L));
        assertTrue(high.hasConcerningAdverseReactions());
    }
}
