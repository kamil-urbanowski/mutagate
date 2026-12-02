package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate19Test {

    @Test
    void strengthIsOneAtOrAboveEightyPercent() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(
                (MedicalEventRepository) null, (MedicationDosageRepository) null);

        assertEquals(1.0, service.calculateCorrelationStrength(80.0), 0.0);
        assertEquals(1.0, service.calculateCorrelationStrength(100.0), 0.0);
    }
}
