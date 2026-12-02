package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate1Test {

    @Test
    void ofSlicesPagesAndComputesFlags() {
        List<Integer> data = List.of(1, 2, 3, 4, 5, 6, 7);

        PaginatedResponse<Integer> middle = PaginatedResponse.of(data, 1, 3);
        assertEquals(List.of(4, 5, 6), middle.content());
        assertEquals(7, middle.totalElements());
        assertEquals(3, middle.totalPages());
        assertEquals(1, middle.page());
        assertEquals(3, middle.size());
        assertFalse(middle.first());
        assertFalse(middle.last());

        PaginatedResponse<Integer> firstPage = PaginatedResponse.of(data, 0, 3);
        assertEquals(List.of(1, 2, 3), firstPage.content());
        assertTrue(firstPage.first());
        assertFalse(firstPage.last());

        PaginatedResponse<Integer> lastPage = PaginatedResponse.of(data, 2, 3);
        assertEquals(List.of(7), lastPage.content());
        assertFalse(lastPage.first());
        assertTrue(lastPage.last());

        PaginatedResponse<Integer> beyond = PaginatedResponse.of(data, 5, 3);
        assertTrue(beyond.content().isEmpty());
        assertEquals(7, beyond.totalElements());
        assertEquals(3, beyond.totalPages());
        assertFalse(beyond.first());
        assertTrue(beyond.last());

        PaginatedResponse<Integer> exact = PaginatedResponse.of(List.of(1, 2, 3, 4), 1, 2);
        assertEquals(List.of(3, 4), exact.content());
        assertEquals(2, exact.totalPages());
        assertTrue(exact.last());

        PaginatedResponse<Integer> emptyInput = PaginatedResponse.of(List.of(), 0, 5);
        assertTrue(emptyInput.content().isEmpty());
        assertEquals(0, emptyInput.totalElements());
        assertEquals(0, emptyInput.totalPages());
        assertTrue(emptyInput.first());
        assertTrue(emptyInput.last());
    }
}
