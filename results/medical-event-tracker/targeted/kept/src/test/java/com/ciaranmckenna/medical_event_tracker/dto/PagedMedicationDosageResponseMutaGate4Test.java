package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class PagedMedicationDosageResponseMutaGate4Test {

    @Test
    void ofComputesTotalPagesByDividingAndRoundingUp() {
        PagedMedicationDosageResponse response = PagedMedicationDosageResponse.of(
                Collections.emptyList(), 2, 10, 25L, "administrationTime", "DESC");

        assertEquals(3, response.totalPages());
        assertTrue(response.last());
        assertFalse(response.hasNext());
        assertTrue(response.hasPrevious());
        assertFalse(response.first());
        assertEquals(25L, response.totalElements());
    }
}
