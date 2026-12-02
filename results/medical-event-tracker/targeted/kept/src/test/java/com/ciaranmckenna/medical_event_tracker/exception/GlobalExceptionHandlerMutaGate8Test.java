package com.ciaranmckenna.medical_event_tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerMutaGate8Test {

    @SuppressWarnings("unused")
    void sample(String value) {
    }

    @Test
    void validationErrorsUseFieldNameForFieldErrorsAndObjectNameForObjectErrors() throws Exception {
        Method method = GlobalExceptionHandlerMutaGate8Test.class.getDeclaredMethod("sample", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);

        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult("target", "requestObject");
        bindingResult.addError(new FieldError("requestObject", "someField", "field message"));
        bindingResult.addError(new ObjectError("classLevelObject", "class message"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<GlobalExceptionHandler.ValidationErrorResponse> response =
                handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        GlobalExceptionHandler.ValidationErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("VALIDATION_FAILED", body.code());

        Map<String, String> expected = Map.of(
                "someField", "field message",
                "classLevelObject", "class message");
        assertEquals(expected, body.fieldErrors());
    }
}
