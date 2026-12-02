package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate29Test {

    @Test
    void getSymptomEventRate_dividesSymptomEventsByTotalEvents() {
        LocalDateTime now = LocalDateTime.now();
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                now.minusDays(10),
                now,
                20L,
                4L,
                20.0,
                3L,
                1L,
                50.0,
                0.5,
                Map.of("week1", List.of(1L, 2L)),
                now
        );

        assertEquals(75.0, analysis.getSymptomEventRate(), 0.0001);
    }
}
