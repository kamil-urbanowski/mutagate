package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerMutaGate1Test {

    @SuppressWarnings("unused")
    void sample(String arg) {
    }

    @Test
    void validationErrorsAreFormattedAsFieldColonMessage() throws Exception {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "name", "must not be blank"));
        bindingResult.addError(new FieldError("target", "age", "must be positive"));

        MethodParameter parameter = new MethodParameter(
                GlobalExceptionHandlerMutaGate1Test.class.getDeclaredMethod("sample", String.class), 0);
        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(parameter, bindingResult);

        ProblemDetail detail = new GlobalExceptionHandler().handleValidation(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), detail.getStatus());
        assertEquals("Validation Failed", detail.getTitle());
        assertEquals(
                List.of("name: must not be blank", "age: must be positive"),
                detail.getProperties().get("errors"));
    }
}
