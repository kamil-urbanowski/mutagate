package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicalEventSearchRequestMutaGate1Test {

    @Test
    void hasFilters_onlySeveritiesDeterminesResult() {
        MedicalEventSearchRequest withSeverities = new MedicalEventSearchRequest(
                UUID.randomUUID(), null, null, List.of(MedicalEventSeverity.SEVERE),
                null, null, null, null, null, null, null);
        assertTrue(withSeverities.hasFilters());

        MedicalEventSearchRequest emptySeverities = new MedicalEventSearchRequest(
                UUID.randomUUID(), null, null, List.of(),
                null, null, null, null, null, null, null);
        assertFalse(emptySeverities.hasFilters());
    }
}
