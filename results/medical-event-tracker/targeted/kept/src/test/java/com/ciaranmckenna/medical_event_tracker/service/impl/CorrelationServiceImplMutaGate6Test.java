package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate6Test {

    @Test
    void calculateCorrelationPercentageDividesEventsByDosages() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        assertEquals(25.0, service.calculateCorrelationPercentage(4, 1), 1e-9);
        assertEquals(50.0, service.calculateCorrelationPercentage(10, 5), 1e-9);
    }
}
