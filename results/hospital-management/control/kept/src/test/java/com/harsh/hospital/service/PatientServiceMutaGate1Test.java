package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PatientServiceMutaGate1Test {

    private static AppUserDetails adminCaller() throws Exception {
        Constructor<?> detailsCtor = AppUserDetails.class.getConstructors()[0];
        Class<?> userType = detailsCtor.getParameterTypes()[0];
        Constructor<?> userCtor = userType.getDeclaredConstructor();
        userCtor.setAccessible(true);
        Object user = userCtor.newInstance();

        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object admin = Enum.valueOf((Class) roleType, "ADMIN");
        for (Method m : userType.getMethods()) {
            if (m.getName().equals("setRole") && m.getParameterCount() == 1) {
                m.invoke(user, admin);
            }
        }
        return (AppUserDetails) detailsCtor.newInstance(user);
    }

    @Test
    void getReturnsMappedPatientWhenFoundAndThrowsNotFoundWhenMissing() throws Exception {
        Patient stored = Patient.builder().build();
        Map<Long, Patient> data = new HashMap<>();
        data.put(7L, stored);
        List<Object> lookedUp = new ArrayList<>();
        List<Object> mapped = new ArrayList<>();

        InvocationHandler repoHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "findById":
                    lookedUp.add(args[0]);
                    return Optional.ofNullable(data.get((Long) args[0]));
                case "toString":
                    return "repoProxy";
                case "hashCode":
                    return 1;
                case "equals":
                    return proxy == args[0];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };
        PatientRepository repo = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {PatientRepository.class}, repoHandler);

        PatientResponse expected = new PatientResponse(7L, "Jane Doe", "j@d.com", "123", null, "F");
        InvocationHandler mapperHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "toResponse":
                    mapped.add(args[0]);
                    return expected;
                case "toString":
                    return "mapperProxy";
                case "hashCode":
                    return 2;
                case "equals":
                    return proxy == args[0];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        };
        PatientMapper mapper = (PatientMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {PatientMapper.class}, mapperHandler);

        PatientService service = new PatientService(repo, mapper);
        AppUserDetails caller = adminCaller();

        PatientResponse result = service.get(7L, caller);

        assertSame(expected, result);
        assertEquals(1, mapped.size());
        assertSame(stored, mapped.get(0));
        assertEquals(List.of(7L), lookedUp);

        mapped.clear();
        assertThrows(NotFoundException.class, () -> service.get(99L, caller));
        assertEquals(List.of(7L, 99L), lookedUp);
        assertEquals(0, mapped.size());
    }
}
