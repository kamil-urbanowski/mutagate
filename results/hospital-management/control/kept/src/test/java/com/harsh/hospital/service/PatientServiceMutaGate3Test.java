package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientRequest;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PatientServiceMutaGate3Test {

    @Test
    void constructorStoresBothDependenciesAndCreateUsesThem() {
        Patient mapped = new Patient();
        Patient saved = new Patient();
        PatientRequest request =
                new PatientRequest("Jane Doe", "jane@example.com", "555", LocalDate.of(1990, 1, 1), "F");
        PatientResponse expected =
                new PatientResponse(7L, "Jane Doe", "jane@example.com", "555", LocalDate.of(1990, 1, 1), "F");

        List<Object> savedArgs = new ArrayList<>();
        List<Object> toEntityArgs = new ArrayList<>();
        List<Object> toResponseArgs = new ArrayList<>();

        PatientRepository repository = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "save":
                            savedArgs.add(args[0]);
                            return saved;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "repositoryStub";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        PatientMapper mapper = (PatientMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientMapper.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toEntity":
                            toEntityArgs.add(args[0]);
                            return mapped;
                        case "toResponse":
                            toResponseArgs.add(args[0]);
                            return expected;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "mapperStub";
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        PatientService service = new PatientService(repository, mapper);

        PatientResponse actual = service.create(request);

        assertSame(expected, actual);
        assertEquals(1, toEntityArgs.size());
        assertSame(request, toEntityArgs.get(0));
        assertEquals(1, savedArgs.size());
        assertSame(mapped, savedArgs.get(0));
        assertEquals(1, toResponseArgs.size());
        assertSame(saved, toResponseArgs.get(0));
    }
}
