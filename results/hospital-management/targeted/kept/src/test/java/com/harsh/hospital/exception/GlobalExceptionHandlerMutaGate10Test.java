package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerMutaGate10Test {

    static class Target {
        public void method(String arg) {
        }
    }

    @Test
    void handleValidationReturnsProblemDetailWithErrors() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "name", "must not be blank"));
        bindingResult.addError(new FieldError("target", "age", "must be positive"));

        MethodParameter parameter = new MethodParameter(
                Target.class.getMethod("method", String.class), 0);
        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(parameter, bindingResult);

        ProblemDetail detail = new GlobalExceptionHandler().handleValidation(ex);

        assertNotNull(detail);
        assertEquals(HttpStatus.BAD_REQUEST.value(), detail.getStatus());
        assertEquals("Validation Failed", detail.getTitle());
        assertEquals("One or more fields are invalid.", detail.getDetail());
        assertNotNull(detail.getProperties());
        assertEquals(
                List.of("name: must not be blank", "age: must be positive"),
                detail.getProperties().get("errors"));
    }
}
