package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate2Test {

    @Test
    void emptyReturnsEmptyImmutableContentWithGivenPageAndSizeAndFlags() {
        PaginatedResponse<String> response = PaginatedResponse.empty(3, 25);

        assertTrue(response.content().isEmpty());
        assertEquals(0, response.totalElements());
        assertEquals(0, response.totalPages());
        assertEquals(3, response.page());
        assertEquals(25, response.size());
        assertTrue(response.first());
        assertTrue(response.last());
        assertThrows(UnsupportedOperationException.class, () -> response.content().add("x"));
        assertEquals(List.of(), response.content());
    }
}
