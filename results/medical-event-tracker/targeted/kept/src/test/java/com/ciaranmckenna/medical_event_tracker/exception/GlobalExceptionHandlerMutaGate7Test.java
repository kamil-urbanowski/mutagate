package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

class GlobalExceptionHandlerMutaGate7Test {

    private static class Target {
        String name;
    }

    @Test
    void handleValidationErrorsCollectsFieldAndObjectErrors() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Target(), "target");
        bindingResult.addError(new FieldError("target", "name", "Name is required"));
        bindingResult.addError(new ObjectError("target", "Class level problem"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(
                (org.springframework.core.MethodParameter) null, bindingResult) {
        };

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<GlobalExceptionHandler.ValidationErrorResponse> response =
                handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        GlobalExceptionHandler.ValidationErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("VALIDATION_FAILED", body.code());
        Map<String, String> fieldErrors = body.fieldErrors();
        assertEquals(2, fieldErrors.size());
        assertEquals("Name is required", fieldErrors.get("name"));
        assertEquals("Class level problem", fieldErrors.get("target"));
    }
}
