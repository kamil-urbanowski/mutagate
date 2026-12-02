package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate6Test {

    @Test
    void lastPageHasNoNextPage() {
        PagedMedicationDosageResponse response = PagedMedicationDosageResponse.of(
                List.of(), 2, 10, 30L, "administrationTime", "DESC");

        assertEquals(3, response.totalPages());
        assertTrue(response.last());
        assertFalse(response.hasNext());
        assertTrue(response.hasPrevious());
        assertFalse(response.first());
    }
}
