package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;

class PatientServiceMutaGate3Test {

    private static void fillFields(Object target, Object user, Class<?> userType) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                if (f.getType().isEnum()) {
                    for (Object constant : f.getType().getEnumConstants()) {
                        if (((Enum<?>) constant).name().equals("ADMIN")) {
                            f.set(target, constant);
                        }
                    }
                } else if (user != null && f.getType() == userType) {
                    f.set(target, user);
                }
            }
        }
    }

    @Test
    void getReturnsMappedResponseForExistingPatient() throws Exception {
        ObjenesisStd objenesis = new ObjenesisStd();
        Class<?> userType = AppUserDetails.class.getConstructors()[0].getParameterTypes()[0];
        Object user = objenesis.newInstance(userType);
        fillFields(user, null, userType);
        AppUserDetails caller = objenesis.newInstance(AppUserDetails.class);
        fillFields(caller, user, userType);

        Patient patient = new Patient();
        PatientResponse expected = new PatientResponse(7L, "Jane Doe", "j@x.com", "123", null, "F");
        List<Object> mapped = new ArrayList<>();

        PatientRepository repo = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findById")) {
                        return Optional.of(patient);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        PatientMapper mapper = (PatientMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientMapper.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("toResponse")) {
                        mapped.add(args[0]);
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientService service = new PatientService(repo, mapper);
        PatientResponse actual = service.get(7L, caller);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(1, mapped.size());
        assertSame(patient, mapped.get(0));
    }
}
