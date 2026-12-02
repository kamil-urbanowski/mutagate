package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate21Test {

    @Test
    void calculateCorrelationStrengthReturnsPointSixForFortyToSixtyRange() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                (MedicalEventRepository) null,
                (MedicationDosageRepository) null);

        assertEquals(0.6, service.calculateCorrelationStrength(40.0), 0.0);
        assertEquals(0.6, service.calculateCorrelationStrength(50.0), 0.0);
        assertEquals(0.6, service.calculateCorrelationStrength(59.9), 0.0);
    }
}
