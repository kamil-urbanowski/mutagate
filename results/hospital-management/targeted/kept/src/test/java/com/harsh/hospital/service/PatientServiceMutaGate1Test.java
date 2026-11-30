package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientRequest;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PatientServiceMutaGate1Test {

    @Test
    void createReturnsMappedResponseOfSavedPatient() {
        PatientRequest request =
                new PatientRequest("Jane Doe", "jane@example.com", "123", LocalDate.of(1990, 1, 1), "F");
        Patient entity = new Patient();
        Patient saved = new Patient();
        PatientResponse expected =
                new PatientResponse(5L, "Jane Doe", "jane@example.com", "123", LocalDate.of(1990, 1, 1), "F");

        PatientRepository repository = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) {
                        assertSame(entity, args[0]);
                        return saved;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientMapper mapper = (PatientMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientMapper.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("toEntity")) {
                        return entity;
                    }
                    if (method.getName().equals("toResponse")) {
                        assertSame(saved, args[0]);
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientService service = new PatientService(repository, mapper);

        PatientResponse result = service.create(request);

        assertNotNull(result);
        assertSame(expected, result);
    }
}
