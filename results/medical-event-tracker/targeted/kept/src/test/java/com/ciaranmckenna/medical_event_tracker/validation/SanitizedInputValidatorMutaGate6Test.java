package com.ciaranmckenna.medical_event_tracker.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.ciaranmckenna.medical_event_tracker.util.InputSanitizer;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SanitizedInputValidatorMutaGate6Test {

    @Test
    void unsafeInputDisablesDefaultViolationBeforeBuildingCustomOne() throws Exception {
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

        List<String> calls = new ArrayList<>();
        ConstraintValidatorContext[] contextHolder = new ConstraintValidatorContext[1];

        InvocationHandler builderHandler = (proxy, method, args) -> {
            if (method.getName().equals("addConstraintViolation")) {
                calls.add("add");
                return contextHolder[0];
            }
            return null;
        };

        InvocationHandler contextHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "disableDefaultConstraintViolation":
                    calls.add("disable");
                    return null;
                case "buildConstraintViolationWithTemplate":
                    calls.add("build");
                    return Proxy.newProxyInstance(
                            getClass().getClassLoader(),
                            new Class<?>[] {method.getReturnType()},
                            builderHandler);
                default:
                    return null;
            }
        };

        contextHolder[0] = (ConstraintValidatorContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {ConstraintValidatorContext.class},
                contextHandler);

        boolean result = validator.isValid("<script>alert(1)</script>", contextHolder[0]);

        assertFalse(result);
        assertEquals(List.of("disable", "build", "add"), calls);
    }
}
