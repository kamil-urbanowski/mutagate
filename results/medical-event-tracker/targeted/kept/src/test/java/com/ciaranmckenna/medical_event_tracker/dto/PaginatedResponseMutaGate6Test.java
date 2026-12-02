package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate6Test {

    @Test
    void lastPageIsFlaggedLastAndEarlierPageIsNot() {
        List<String> items = List.of("a", "b", "c", "d", "e");

        PaginatedResponse<String> lastPage = PaginatedResponse.of(items, 2, 2);
        assertEquals(3, lastPage.totalPages());
        assertEquals(List.of("e"), lastPage.content());
        assertTrue(lastPage.last());
        assertFalse(lastPage.first());

        PaginatedResponse<String> firstPage = PaginatedResponse.of(items, 0, 2);
        assertFalse(firstPage.last());
        assertTrue(firstPage.first());
    }
}
