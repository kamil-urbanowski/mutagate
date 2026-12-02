package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate7Test {

    @Test
    void firstFlagIsTrueOnlyForPageZero() {
        PagedMedicationDosageResponse firstPage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 0, 10, 35L, "createdAt", "ASC");
        PagedMedicationDosageResponse secondPage =
                PagedMedicationDosageResponse.of(Collections.emptyList(), 1, 10, 35L, "createdAt", "ASC");

        assertTrue(firstPage.first());
        assertFalse(secondPage.first());
    }
}
