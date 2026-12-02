package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate2Test {

    @Test
    void pageStartingExactlyAtTotalElementsReturnsImmutableEmptyContent() {
        List<String> source = new ArrayList<>(List.of("a", "b", "c", "d"));

        // start = 2 * 2 = 4 == totalElements, so the original returns List.of()
        PaginatedResponse<String> response = PaginatedResponse.of(source, 2, 2);

        assertTrue(response.content().isEmpty());
        assertEquals(4, response.totalElements());
        assertEquals(2, response.totalPages());
        assertEquals(2, response.page());
        assertEquals(2, response.size());

        // List.of() is immutable; a subList of an ArrayList would accept the add
        assertThrows(UnsupportedOperationException.class, () -> response.content().add("x"));
    }
}
