package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagedMedicationDosageResponseMutaGate8Test {

    @Test
    void isLastIsTrueOnlyOnFinalPage() {
        // 25 elements, size 10 -> 3 pages (0,1,2)
        PagedMedicationDosageResponse middle =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 1, 10, 25L, "id", "ASC");
        PagedMedicationDosageResponse lastPage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 2, 10, 25L, "id", "ASC");
        PagedMedicationDosageResponse firstPage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 0, 10, 25L, "id", "ASC");

        assertEquals(3, middle.totalPages());

        assertFalse(firstPage.last());
        assertFalse(middle.last());
        assertTrue(lastPage.last());

        assertTrue(firstPage.hasNext());
        assertTrue(middle.hasNext());
        assertFalse(lastPage.hasNext());
    }
}
