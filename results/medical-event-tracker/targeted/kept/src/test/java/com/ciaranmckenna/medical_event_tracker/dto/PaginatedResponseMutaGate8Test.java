package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate8Test {

    @Test
    void ofComputesFirstLastAndContentForEachPage() {
        List<Integer> data = List.of(1, 2, 3, 4, 5);

        PaginatedResponse<Integer> first = PaginatedResponse.of(data, 0, 2);
        assertEquals(List.of(1, 2), first.content());
        assertEquals(5, first.totalElements());
        assertEquals(3, first.totalPages());
        assertEquals(0, first.page());
        assertEquals(2, first.size());
        assertTrue(first.first());
        assertFalse(first.last());

        PaginatedResponse<Integer> middle = PaginatedResponse.of(data, 1, 2);
        assertEquals(List.of(3, 4), middle.content());
        assertFalse(middle.first());
        assertFalse(middle.last());

        PaginatedResponse<Integer> last = PaginatedResponse.of(data, 2, 2);
        assertEquals(List.of(5), last.content());
        assertFalse(last.first());
        assertTrue(last.last());

        PaginatedResponse<Integer> beyond = PaginatedResponse.of(data, 3, 2);
        assertEquals(List.of(), beyond.content());
        assertFalse(beyond.first());
        assertTrue(beyond.last());

        PaginatedResponse<Integer> exactEnd = PaginatedResponse.of(List.of(1, 2, 3, 4), 2, 2);
        assertEquals(List.of(), exactEnd.content());
        assertTrue(exactEnd.last());
    }
}
