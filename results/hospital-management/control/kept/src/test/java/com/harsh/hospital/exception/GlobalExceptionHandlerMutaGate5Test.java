package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate5Test {

    @Test
    void handleBusinessRuleReturnsUnprocessableEntityProblemDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleBusinessRule(
                new BusinessRuleException("Cannot book appointment in the past."));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), result.getStatus());
        assertEquals("Unprocessable Entity", result.getTitle());
        assertEquals("Cannot book appointment in the past.", result.getDetail());
        assertNull(result.getProperties());
    }
}
