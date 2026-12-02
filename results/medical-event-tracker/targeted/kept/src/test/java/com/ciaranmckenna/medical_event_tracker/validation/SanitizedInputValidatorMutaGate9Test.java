package com.ciaranmckenna.medical_event_tracker.validation;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SanitizedInputValidatorMutaGate9Test {

    @Test
    void unsafeInputIsRejectedAndViolationIsBuilt() throws Exception {
        SanitizedInputValidator validator = new SanitizedInputValidator();

        InputSanitizer unsafeSanitizer = new InputSanitizer() {
            @Override
            public boolean isSafeInput(String input) {
                return false;
            }
        };
        Field field = SanitizedInputValidator.class.getDeclaredField("inputSanitizer");
        field.setAccessible(true);
        field.set(validator, unsafeSanitizer);

        List<String> templates = new ArrayList<>();
        ConstraintValidatorContext[] holder = new ConstraintValidatorContext[1];

        InvocationHandler builderHandler = (proxy, method, args) -> {
            if (method.getReturnType() == ConstraintValidatorContext.class) {
                return holder[0];
            }
            return null;
        };
        Class<?> builderType = ConstraintValidatorContext.ConstraintViolationBuilder.class;
        Object builder = Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {builderType}, builderHandler);

        InvocationHandler contextHandler = (proxy, method, args) -> {
            if (method.getName().equals("buildConstraintViolationWithTemplate")) {
                templates.add((String) args[0]);
                return builder;
            }
            return null;
        };
        holder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                contextHandler);

        boolean result = validator.isValid("<script>alert(1)</script>", holder[0]);

        assertFalse(result);
        assertEquals(1, templates.size());
        assertEquals(
                "Input contains potentially dangerous content that could pose security risks",
                templates.get(0));
    }
}
