package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate5Test {

    @Test
    void ofReturnsCorrectSliceForSecondPage() {
        List<String> items = List.of("a", "b", "c", "d", "e");

        PaginatedResponse<String> response = PaginatedResponse.of(items, 1, 2);

        assertEquals(List.of("c", "d"), response.content());
        assertEquals(5, response.totalElements());
        assertEquals(3, response.totalPages());
        assertEquals(1, response.page());
        assertEquals(2, response.size());
        assertFalse(response.first());
        assertFalse(response.last());
    }
}
