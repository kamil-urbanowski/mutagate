package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

class MedicationCorrelationAnalysisMutaGate13Test {

    @Test
    void hasConcerningAdverseReactions_returnsFalseWhenTotalEventsIsZero() {
        MedicationCorrelationAnalysis analysis = new MedicationCorrelationAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                5L,
                0L,
                0.0,
                0.0,
                Map.of(MedicalEventCategory.ADVERSE_REACTION, 3L),
                Map.of(MedicalEventSeverity.MILD, 3L),
                LocalDateTime.now()
        );

        assertFalse(analysis.hasConcerningAdverseReactions());
    }
}
