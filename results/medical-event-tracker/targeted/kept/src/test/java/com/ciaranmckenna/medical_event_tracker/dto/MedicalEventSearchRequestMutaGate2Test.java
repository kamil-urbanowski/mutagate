package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicalEventSearchRequestMutaGate2Test {

    @Test
    void hasFilters_DependsOnMedicationIdsOnly() {
        MedicalEventSearchRequest withMedicationIds = new MedicalEventSearchRequest(
                null, null, null, null, List.of(UUID.randomUUID()), null, null, null, null, null, null);
        assertTrue(withMedicationIds.hasFilters());

        MedicalEventSearchRequest withEmptyMedicationIds = new MedicalEventSearchRequest(
                null, null, null, null, List.of(), null, null, null, null, null, null);
        assertFalse(withEmptyMedicationIds.hasFilters());

        MedicalEventSearchRequest withNullMedicationIds = new MedicalEventSearchRequest(
                null, null, null, null, null, null, null, null, null, null, null);
        assertFalse(withNullMedicationIds.hasFilters());
    }
}
