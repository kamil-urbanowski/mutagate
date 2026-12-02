package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagedMedicationDosageResponseMutaGate11Test {

    @Test
    void ofBuildsResponseWithComputedPaginationMetadata() {
        List<MedicationDosageResponse> dosages = Collections.emptyList();

        PagedMedicationDosageResponse response =
                PagedMedicationDosageResponse.of(dosages, 1, 10, 25L, "administrationTime", "DESC");

        assertNotNull(response);
        assertSame(dosages, response.content());
        assertEquals(1, response.page());
        assertEquals(10, response.size());
        assertEquals(25L, response.totalElements());
        assertEquals(3, response.totalPages());
        assertFalse(response.first());
        assertFalse(response.last());
        assertTrue(response.hasNext());
        assertTrue(response.hasPrevious());
        assertEquals("administrationTime", response.sortBy());
        assertEquals("DESC", response.sortDirection());
    }
}
