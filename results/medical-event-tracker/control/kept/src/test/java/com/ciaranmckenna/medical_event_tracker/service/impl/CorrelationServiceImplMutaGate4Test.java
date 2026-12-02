package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate4Test {

    @Test
    void calculateCorrelationStrengthMapsBoundariesAndInteriorValues() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        double delta = 0.0;

        // Top band
        assertEquals(1.0, service.calculateCorrelationStrength(100.0), delta);
        assertEquals(1.0, service.calculateCorrelationStrength(80.0), delta);
        assertEquals(1.0, service.calculateCorrelationStrength(150.0), delta);
        assertEquals(0.8, service.calculateCorrelationStrength(79.999), delta);

        // 60 band
        assertEquals(0.8, service.calculateCorrelationStrength(60.0), delta);
        assertEquals(0.8, service.calculateCorrelationStrength(70.0), delta);
        assertEquals(0.6, service.calculateCorrelationStrength(59.999), delta);

        // 40 band
        assertEquals(0.6, service.calculateCorrelationStrength(40.0), delta);
        assertEquals(0.6, service.calculateCorrelationStrength(50.0), delta);
        assertEquals(0.4, service.calculateCorrelationStrength(39.999), delta);

        // 20 band
        assertEquals(0.4, service.calculateCorrelationStrength(20.0), delta);
        assertEquals(0.4, service.calculateCorrelationStrength(30.0), delta);
        assertEquals(0.2, service.calculateCorrelationStrength(19.999), delta);

        // lowest positive band
        assertEquals(0.2, service.calculateCorrelationStrength(10.0), delta);
        assertEquals(0.2, service.calculateCorrelationStrength(0.001), delta);

        // zero and negative
        assertEquals(0.0, service.calculateCorrelationStrength(0.0), delta);
        assertEquals(0.0, service.calculateCorrelationStrength(-5.0), delta);
    }
}
