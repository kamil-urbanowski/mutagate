package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate9Test {

    @Test
    void hasNextReflectsWhetherMorePagesRemain() {
        // 25 elements, size 10 -> 3 pages (0,1,2)
        PagedMedicationDosageResponse firstPage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 0, 10, 25, "id", "ASC");
        PagedMedicationDosageResponse middlePage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 1, 10, 25, "id", "ASC");
        PagedMedicationDosageResponse lastPage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 2, 10, 25, "id", "ASC");

        assertTrue(firstPage.hasNext());
        assertTrue(middlePage.hasNext());
        assertFalse(lastPage.hasNext());
    }
}
