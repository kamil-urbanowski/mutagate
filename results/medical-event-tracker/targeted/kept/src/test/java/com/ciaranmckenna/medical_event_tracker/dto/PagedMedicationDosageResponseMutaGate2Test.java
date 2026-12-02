package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate2Test {

    @Test
    void lastPageHasNoNextAndEarlierPageHasNext() {
        PagedMedicationDosageResponse lastPage = PagedMedicationDosageResponse.of(
                Collections.emptyList(), 1, 10, 20L, "administrationTime", "DESC");

        assertEquals(2, lastPage.totalPages());
        assertTrue(lastPage.last());
        assertFalse(lastPage.hasNext());
        assertTrue(lastPage.hasPrevious());

        PagedMedicationDosageResponse firstPage = PagedMedicationDosageResponse.of(
                Collections.emptyList(), 0, 10, 20L, "administrationTime", "DESC");

        assertTrue(firstPage.hasNext());
        assertFalse(firstPage.last());
    }
}
