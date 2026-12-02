package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate4Test {

    @Test
    void ofComputesTotalPagesByRoundingUpDivision() {
        List<Integer> content = List.of(1, 2, 3, 4, 5);

        PaginatedResponse<Integer> response = PaginatedResponse.of(content, 0, 2);

        assertEquals(5, response.totalElements());
        assertEquals(3, response.totalPages());
        assertEquals(List.of(1, 2), response.content());
        assertTrue(response.first());
        assertFalse(response.last());

        PaginatedResponse<Integer> lastPage = PaginatedResponse.of(content, 2, 2);
        assertEquals(3, lastPage.totalPages());
        assertEquals(List.of(5), lastPage.content());
        assertTrue(lastPage.last());
    }
}
