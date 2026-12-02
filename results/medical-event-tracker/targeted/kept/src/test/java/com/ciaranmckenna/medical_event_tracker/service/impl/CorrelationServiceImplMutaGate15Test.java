package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate15Test {

    @Test
    void calculateCorrelationStrengthMapsBoundariesAroundSixtyPercent() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        assertEquals(0.8, service.calculateCorrelationStrength(60.0), 0.0);
        assertEquals(0.8, service.calculateCorrelationStrength(70.0), 0.0);
        assertEquals(0.8, service.calculateCorrelationStrength(79.9), 0.0);
        assertEquals(0.6, service.calculateCorrelationStrength(59.9), 0.0);
        assertEquals(1.0, service.calculateCorrelationStrength(80.0), 0.0);
    }
}
