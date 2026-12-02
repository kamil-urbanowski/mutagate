package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationCorrelationAnalysisMutaGate12Test {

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
                Map.of(MedicalEventSeverity.MILD, 1L),
                LocalDateTime.now()
        );
    }

    @Test
    void hasConcerningAdverseReactions_respectsThreshold() {
        // 5 of 10 = 50% > 20%  -> concerning
        MedicationCorrelationAnalysis high = build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 5L));
        assertTrue(high.hasConcerningAdverseReactions());

        // 1 of 10 = 10% < 20%  -> not concerning
        MedicationCorrelationAnalysis low = build(10L, Map.of(MedicalEventCategory.ADVERSE_REACTION, 1L));
        assertFalse(low.hasConcerningAdverseReactions());

        // no adverse reactions at all -> not concerning
        MedicationCorrelationAnalysis none = build(10L, Map.of(MedicalEventCategory.SYMPTOM, 10L));
        assertFalse(none.hasConcerningAdverseReactions());
    }
}
