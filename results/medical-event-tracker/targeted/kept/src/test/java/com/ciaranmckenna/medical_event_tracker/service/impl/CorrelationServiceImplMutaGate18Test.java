package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate18Test {

    @Test
    void calculateCorrelationStrengthCoversLowPositiveAndZero() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                (MedicalEventRepository) null,
                (MedicationDosageRepository) null);

        assertEquals(0.2, service.calculateCorrelationStrength(10.0), 0.0001);
        assertEquals(0.2, service.calculateCorrelationStrength(0.5), 0.0001);
        assertEquals(0.0, service.calculateCorrelationStrength(0.0), 0.0001);
        assertEquals(0.0, service.calculateCorrelationStrength(-5.0), 0.0001);
    }
}
