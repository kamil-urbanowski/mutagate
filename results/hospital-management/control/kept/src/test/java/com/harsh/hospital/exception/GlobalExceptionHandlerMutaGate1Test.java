package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerMutaGate1Test {

    static class Target {
    }

    @Test
    void handleValidationReturnsBadRequestWithFormattedFieldErrors() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Target(), "target");
        bindingResult.addError(new FieldError("target", "name", "must not be blank"));
        bindingResult.addError(new FieldError("target", "age", "must be positive"));

        java.lang.reflect.Method method = GlobalExceptionHandlerMutaGate1Test.class
                .getDeclaredMethod("dummy", String.class);
        org.springframework.core.MethodParameter parameter =
                new org.springframework.core.MethodParameter(method, 0);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ProblemDetail detail = handler.handleValidation(ex);

        assertNotNull(detail);
        assertEquals(HttpStatus.BAD_REQUEST.value(), detail.getStatus());
        assertEquals("Validation Failed", detail.getTitle());
        assertEquals("One or more fields are invalid.", detail.getDetail());

        Map<String, Object> props = detail.getProperties();
        assertNotNull(props);
        assertEquals(List.of("name: must not be blank", "age: must be positive"), props.get("errors"));
    }

    @SuppressWarnings("unused")
    private void dummy(String arg) {
    }
}
