package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class MedicationDosageSearchRequestMutaGate12Test {

    @Test
    void hasFiltersReturnsFalseWhenNoCriteriaSpecified() {
        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                java.util.UUID.randomUUID(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertFalse(request.hasFilters());
    }
}
