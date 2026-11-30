package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class DoctorServiceMutaGate3Test {

    @Test
    void constructorWiresRepositoryAndMapperIntoService() {
        Doctor mapped = new Doctor();
        Doctor saved = new Doctor();
        DoctorRequest request = new DoctorRequest("Dr. Who", "Cardiology", "who@example.com", "123");
        DoctorResponse expected = new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@example.com", "123");

        AtomicReference<DoctorRequest> mapperRequest = new AtomicReference<>();
        AtomicReference<Doctor> repoSaveArg = new AtomicReference<>();
        AtomicReference<Doctor> toResponseArg = new AtomicReference<>();

        DoctorMapper mapper = (DoctorMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {DoctorMapper.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toEntity":
                            mapperRequest.set((DoctorRequest) args[0]);
                            return mapped;
                        case "toResponse":
                            toResponseArg.set((Doctor) args[0]);
                            return expected;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) {
                        repoSaveArg.set((Doctor) args[0]);
                        return saved;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DoctorService service = new DoctorService(repository, mapper);

        DoctorResponse actual = service.create(request);

        assertSame(request, mapperRequest.get());
        assertSame(mapped, repoSaveArg.get());
        assertSame(saved, toResponseArg.get());
        assertEquals(expected, actual);
    }
}
