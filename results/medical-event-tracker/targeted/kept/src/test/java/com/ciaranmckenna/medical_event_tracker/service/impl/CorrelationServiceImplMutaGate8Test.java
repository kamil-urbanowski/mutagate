package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate8Test {

    @Test
    void calculateCorrelationPercentageReturnsComputedValues() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        assertEquals(50.0, service.calculateCorrelationPercentage(4, 2), 0.0001);
        assertEquals(100.0, service.calculateCorrelationPercentage(2, 5), 0.0001);
        assertEquals(0.0, service.calculateCorrelationPercentage(0, 3), 0.0001);
    }
}
