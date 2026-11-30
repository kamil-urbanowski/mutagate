package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.harsh.hospital.dto.MeResponse;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;

class MeControllerMutaGate1Test {

    private static final ObjenesisStd OBJENESIS = new ObjenesisStd();

    private static Object populate(Class<?> type, int depth) throws Exception {
        Object instance = OBJENESIS.newInstance(type);
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                String name = f.getName().toLowerCase();
                Class<?> ft = f.getType();
                Object value = null;
                if (ft == String.class) {
                    value = "alice";
                } else if (ft.isEnum()) {
                    value = ft.getEnumConstants()[0];
                } else if (ft == Long.class || ft == long.class) {
                    value = name.contains("patient") ? 7L : name.contains("doctor") ? 9L : 1L;
                } else if (!ft.isPrimitive()
                        && ft.getName().startsWith("com.harsh.")
                        && depth < 3) {
                    value = populate(ft, depth + 1);
                }
                if (value != null) {
                    f.setAccessible(true);
                    f.set(instance, value);
                }
            }
        }
        return instance;
    }

    @Test
    void meMapsPrincipalFieldsIntoResponse() throws Exception {
        AppUserDetails principal = (AppUserDetails) populate(AppUserDetails.class, 0);

        MeResponse response = new MeController().me(principal);

        assertNotNull(response);
        assertEquals(principal.getUsername(), response.username());
        assertEquals(principal.getRole().name(), response.role());
        assertEquals(principal.getPatientId(), response.patientId());
        assertEquals(principal.getDoctorId(), response.doctorId());
    }
}
