package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationImpactAnalysisMutaGate30Test {

    @Test
    void getSymptomEventRate_returnsPercentageOfSymptomEventsOverEventsWithin24Hours() {
        MedicationImpactAnalysis analysis = new MedicationImpactAnalysis(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Medication",
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now(),
                45L,
                8L,
                26.7,
                2L,
                1L,
                60.0,
                0.75,
                Map.of("week1", List.of(1L, 2L)),
                LocalDateTime.now()
        );

        assertEquals(25.0, analysis.getSymptomEventRate(), 1e-9);
    }
}
