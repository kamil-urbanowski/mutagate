package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerMutaGate8Test {

    @Test
    void handleMedicationNotFoundReturnsNotFoundWithCodeMessageAndTimestamp() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        MedicationNotFoundException ex = new MedicationNotFoundException("Medication 42 not found");

        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleMedicationNotFound(ex);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("MEDICATION_NOT_FOUND", body.code());
        assertEquals("Medication 42 not found", body.message());
        assertNotNull(body.timestamp());
        assertTrue(!body.timestamp().isBefore(before));
        assertTrue(!body.timestamp().isAfter(after));
    }
}
