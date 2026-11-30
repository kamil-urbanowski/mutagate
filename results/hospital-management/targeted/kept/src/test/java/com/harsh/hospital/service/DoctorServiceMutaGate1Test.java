package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class DoctorServiceMutaGate1Test {

    @Test
    void createReturnsMappedResponseOfSavedEntity() {
        Doctor mapped = new Doctor();
        Doctor saved = new Doctor();
        DoctorResponse expected = new DoctorResponse(1L, "Jane Doe", "Cardiology", "jane@example.com", "123");
        AtomicReference<Object> savedArg = new AtomicReference<>();
        AtomicReference<Object> responseArg = new AtomicReference<>();

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) {
                        savedArg.set(args[0]);
                        return saved;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DoctorMapper mapper = (DoctorMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {DoctorMapper.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("toEntity")) {
                        return mapped;
                    }
                    if (method.getName().equals("toResponse")) {
                        responseArg.set(args[0]);
                        return expected;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DoctorService service = new DoctorService(repository, mapper);

        DoctorResponse result =
                service.create(new DoctorRequest("Jane Doe", "Cardiology", "jane@example.com", "123"));

        assertNotNull(result);
        assertSame(expected, result);
        assertSame(mapped, savedArg.get());
        assertSame(saved, responseArg.get());
    }
}
