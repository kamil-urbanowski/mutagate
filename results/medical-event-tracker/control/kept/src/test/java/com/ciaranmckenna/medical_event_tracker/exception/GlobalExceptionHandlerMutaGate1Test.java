package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerMutaGate1Test {

    static class Target {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @Test
    void handleValidationErrorsMapsFieldAndObjectErrors() throws Exception {
        Target target = new Target();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "target");
        bindingResult.addError(new FieldError("target", "name", "Name is required"));
        bindingResult.addError(new ObjectError("target", "Class level failure"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(
                null, bindingResult) {
            @Override
            public String getMessage() {
                return "validation";
            }
        };

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<GlobalExceptionHandler.ValidationErrorResponse> response =
                handler.handleValidationErrors(ex);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        GlobalExceptionHandler.ValidationErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("VALIDATION_FAILED", body.code());
        assertEquals("Request validation failed", body.message());

        Map<String, String> errors = body.fieldErrors();
        assertEquals(2, errors.size());
        assertEquals("Name is required", errors.get("name"));
        assertEquals("Class level failure", errors.get("target"));

        assertNotNull(body.timestamp());
        assertTrue(!body.timestamp().isBefore(before) && !body.timestamp().isAfter(after));
    }
}
