package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate1Test {

    @Test
    void ofComputesPaginationMetadataForFirstMiddleLastAndEmptyPages() {
        List<MedicationDosageResponse> content = Collections.emptyList();

        // First page of several, with a partial last page (25 / 10 -> 3 pages)
        PagedMedicationDosageResponse first =
                PagedMedicationDosageResponse.of(content, 0, 10, 25L, "administrationTime", "DESC");
        assertSame(content, first.content());
        assertEquals(0, first.page());
        assertEquals(10, first.size());
        assertEquals(25L, first.totalElements());
        assertEquals(3, first.totalPages());
        assertTrue(first.first());
        assertFalse(first.last());
        assertTrue(first.hasNext());
        assertFalse(first.hasPrevious());
        assertEquals("administrationTime", first.sortBy());
        assertEquals("DESC", first.sortDirection());

        // Middle page
        PagedMedicationDosageResponse middle =
                PagedMedicationDosageResponse.of(content, 1, 10, 25L, "createdAt", "ASC");
        assertEquals(3, middle.totalPages());
        assertFalse(middle.first());
        assertFalse(middle.last());
        assertTrue(middle.hasNext());
        assertTrue(middle.hasPrevious());
        assertEquals("createdAt", middle.sortBy());
        assertEquals("ASC", middle.sortDirection());

        // Last page
        PagedMedicationDosageResponse last =
                PagedMedicationDosageResponse.of(content, 2, 10, 25L, "createdAt", "ASC");
        assertFalse(last.first());
        assertTrue(last.last());
        assertFalse(last.hasNext());
        assertTrue(last.hasPrevious());

        // Exact multiple: 20 / 10 -> 2 pages, no extra page
        PagedMedicationDosageResponse exact =
                PagedMedicationDosageResponse.of(content, 1, 10, 20L, "id", "ASC");
        assertEquals(2, exact.totalPages());
        assertTrue(exact.last());
        assertFalse(exact.hasNext());

        // Empty result set: zero pages, page 0 is both first and last
        PagedMedicationDosageResponse empty =
                PagedMedicationDosageResponse.of(content, 0, 10, 0L, "id", "ASC");
        assertEquals(0, empty.totalPages());
        assertTrue(empty.first());
        assertTrue(empty.last());
        assertFalse(empty.hasNext());
        assertFalse(empty.hasPrevious());

        // Single element, single page
        PagedMedicationDosageResponse single =
                PagedMedicationDosageResponse.of(content, 0, 10, 1L, "id", "ASC");
        assertEquals(1, single.totalPages());
        assertTrue(single.first());
        assertTrue(single.last());
        assertFalse(single.hasNext());
        assertFalse(single.hasPrevious());
    }
}
