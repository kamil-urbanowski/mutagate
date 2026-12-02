package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate7Test {

    private static MedicationDosageSearchRequest withMedicationIds(List<UUID> medicationIds) {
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
    void hasFiltersReflectsMedicationIdsOnly() {
        // null medication IDs and no other filters: no filters
        assertFalse(withMedicationIds(null).hasFilters());

        // empty medication IDs and no other filters: no filters
        assertFalse(withMedicationIds(List.of()).hasFilters());

        // non-empty medication IDs: has filters
        assertTrue(withMedicationIds(List.of(UUID.randomUUID())).hasFilters());
    }
}
