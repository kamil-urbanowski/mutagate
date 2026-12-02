package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerMutaGate5Test {

    @Test
    void handleMedicationNotFoundReturnsNotFoundResponseWithErrorBody() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        MedicationNotFoundException ex = new MedicationNotFoundException("Medication 42 not found");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleMedicationNotFound(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("MEDICATION_NOT_FOUND", body.code());
        assertEquals("Medication 42 not found", body.message());
        assertNotNull(body.timestamp());
    }
}
