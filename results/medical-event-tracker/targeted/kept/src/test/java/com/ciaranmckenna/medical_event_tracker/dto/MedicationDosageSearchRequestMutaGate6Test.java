package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSearchRequestMutaGate6Test {

    private MedicationDosageSearchRequest withMedicationIds(List<UUID> medicationIds) {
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
    void hasFiltersDependsOnMedicationIdsBeingNonEmpty() {
        assertTrue(withMedicationIds(List.of(UUID.randomUUID())).hasFilters());
        assertFalse(withMedicationIds(List.of()).hasFilters());
        assertFalse(withMedicationIds(null).hasFilters());
    }
}
