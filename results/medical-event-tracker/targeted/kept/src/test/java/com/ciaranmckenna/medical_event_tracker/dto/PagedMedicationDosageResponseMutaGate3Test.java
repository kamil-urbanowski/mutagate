package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate3Test {

    @Test
    void hasPreviousIsFalseOnFirstPageAndTrueOnLaterPage() {
        PagedMedicationDosageResponse firstPage = PagedMedicationDosageResponse.of(
                List.of(), 0, 10, 25L, "administrationTime", "ASC");
        PagedMedicationDosageResponse secondPage = PagedMedicationDosageResponse.of(
                List.of(), 1, 10, 25L, "administrationTime", "ASC");

        assertFalse(firstPage.hasPrevious());
        assertTrue(firstPage.first());
        assertTrue(secondPage.hasPrevious());
    }
}
