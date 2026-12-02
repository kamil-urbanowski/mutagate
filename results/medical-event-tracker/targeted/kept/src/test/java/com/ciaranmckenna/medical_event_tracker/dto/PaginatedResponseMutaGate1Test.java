package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate1Test {

    @Test
    void emptyReturnsEmptyFirstAndLastPage() {
        PaginatedResponse<String> response = PaginatedResponse.empty(2, 15);

        assertNotNull(response);
        assertTrue(response.content().isEmpty());
        assertEquals(0, response.totalElements());
        assertEquals(0, response.totalPages());
        assertEquals(2, response.page());
        assertEquals(15, response.size());
        assertTrue(response.first());
        assertTrue(response.last());
    }
}
