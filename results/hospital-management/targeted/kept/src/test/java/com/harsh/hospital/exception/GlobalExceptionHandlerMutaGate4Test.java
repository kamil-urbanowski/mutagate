package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerMutaGate4Test {

    @Test
    void handleBusinessRuleReturnsUnprocessableEntityProblemDetail() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ProblemDetail result = handler.handleBusinessRule(new BusinessRuleException("rule broken"));

        assertNotNull(result);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), result.getStatus());
        assertEquals("Unprocessable Entity", result.getTitle());
        assertEquals("rule broken", result.getDetail());
    }
}
