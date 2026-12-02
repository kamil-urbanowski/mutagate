package com.ciaranmckenna.medical_event_tracker.service.impl;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorrelationServiceImplMutaGate47Test {

    @Test
    void nullPatientIdWithValidMedicationIdIsRejectedWithPatientMessage() {
        CorrelationServiceImpl service = new CorrelationServiceImpl(null, null);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.generateMedicationCorrelationAnalysis(null, UUID.randomUUID()));

        assertEquals("Patient ID cannot be null", ex.getMessage());
    }
}
