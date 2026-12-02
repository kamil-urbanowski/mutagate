package com.ciaranmckenna.medical_event_tracker.dto;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagedMedicationDosageResponseMutaGate10Test {

    @Test
    void hasPreviousIsTrueOnlyWhenPageIsGreaterThanZero() {
        PagedMedicationDosageResponse firstPage = PagedMedicationDosageResponse.of(
                Collections.emptyList(), 0, 10, 30L, "administrationTime", "ASC");
        PagedMedicationDosageResponse secondPage = PagedMedicationDosageResponse.of(
                Collections.emptyList(), 1, 10, 30L, "administrationTime", "ASC");

        assertFalse(firstPage.hasPrevious());
        assertTrue(secondPage.hasPrevious());
    }
}
