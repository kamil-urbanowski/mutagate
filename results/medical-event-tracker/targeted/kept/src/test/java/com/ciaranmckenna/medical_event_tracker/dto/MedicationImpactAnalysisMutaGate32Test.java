package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate32Test {

    private static MedicationImpactAnalysis build(Long eventsWithin24Hours, Long symptomEvents) {
        LocalDateTime now = LocalDateTime.of(2024, 1, 31, 12, 0);
        return new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(30),
                now,
                10L,
                eventsWithin24Hours,
                50.0,
                symptomEvents,
                1L,
                60.0,
                0.5,
                Map.of("week1", List.of(1L, 2L)),
                now
        );
    }

    @Test
    void getSymptomEventRate_coversAllGuardConditionsAndNormalPath() {
        // Normal path: 4 / 10 * 100 = 40.0
        assertEquals(40.0, build(10L, 4L).getSymptomEventRate(), 1e-9);

        // Null eventsWithin24Hours -> 0.0
        assertEquals(0.0, build(null, 4L).getSymptomEventRate(), 1e-9);

        // Zero eventsWithin24Hours with non-null symptoms -> 0.0 (not Infinity)
        assertEquals(0.0, build(0L, 5L).getSymptomEventRate(), 1e-9);

        // Null symptomEvents with non-zero events -> 0.0
        assertEquals(0.0, build(10L, null).getSymptomEventRate(), 1e-9);

        // Another normal value to be safe: 3 / 4 * 100 = 75.0
        assertEquals(75.0, build(4L, 3L).getSymptomEventRate(), 1e-9);
    }
}
