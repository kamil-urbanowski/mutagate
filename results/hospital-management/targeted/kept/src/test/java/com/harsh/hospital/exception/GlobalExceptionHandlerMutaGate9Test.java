package com.harsh.hospital.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerMutaGate9Test {

    public static void sampleTarget(String value) {
    }

    @Test
    void validationErrorsAreExposedAsProblemDetailProperty() throws Exception {
        Method method = GlobalExceptionHandlerMutaGate9Test.class
                .getDeclaredMethod("sampleTarget", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);

        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "name", "must not be blank"));
        bindingResult.addError(new FieldError("target", "age", "must be positive"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        ProblemDetail detail = new GlobalExceptionHandler().handleValidation(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), detail.getStatus());
        assertEquals("Validation Failed", detail.getTitle());
        Map<String, Object> properties = detail.getProperties();
        assertNotNull(properties);
        assertEquals(
                List.of("name: must not be blank", "age: must be positive"),
                properties.get("errors"));
    }
}
