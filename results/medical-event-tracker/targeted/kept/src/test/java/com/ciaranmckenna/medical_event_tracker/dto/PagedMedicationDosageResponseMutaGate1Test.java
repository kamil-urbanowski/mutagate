package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate1Test {

    @Test
    void lastPageIsFlaggedLastWhenPageEqualsTotalPagesMinusOne() {
        PagedMedicationDosageResponse response = PagedMedicationDosageResponse.of(
                Collections.emptyList(), 1, 10, 20L, "administrationTime", "DESC");

        assertEquals(2, response.totalPages());
        assertTrue(response.last());
        assertFalse(response.hasNext());
        assertTrue(response.hasPrevious());
        assertFalse(response.first());
    }
}
