package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate5Test {

    private static MedicationDosageSearchRequest request(List<UUID> medicationIds) {
        return new MedicationDosageSearchRequest(
                UUID.randomUUID(),
                medicationIds,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    @Test
    void hasFiltersReflectsMedicationIds() {
        // Non-empty medication ids is a filter
        assertTrue(request(List.of(UUID.randomUUID())).hasFilters());

        // Null medication ids and no other criteria: no filters
        assertFalse(request(null).hasFilters());

        // Empty medication ids and no other criteria: no filters
        assertFalse(request(List.of()).hasFilters());
    }
}
