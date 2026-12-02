package com.ciaranmckenna.medical_event_tracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseMutaGate3Test {

    @Test
    void lastPageIsMarkedLastWhenPageEqualsTotalPagesMinusOne() {
        List<Integer> content = List.of(1, 2, 3, 4, 5);

        PaginatedResponse<Integer> response = PaginatedResponse.of(content, 2, 2);

        assertEquals(3, response.totalPages());
        assertEquals(List.of(5), response.content());
        assertFalse(response.first());
        assertTrue(response.last());
    }
}
