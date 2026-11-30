package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DoctorServiceMutaGate3Test {

    @Test
    void getThrowsNotFoundExceptionWhenDoctorIsMissing() {
        final Object[] lookedUpId = new Object[1];

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                DoctorRepository.class.getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findById")) {
                        lookedUpId[0] = args[0];
                        return Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DoctorMapper mapper = (DoctorMapper) Proxy.newProxyInstance(
                DoctorMapper.class.getClassLoader(),
                new Class<?>[] {DoctorMapper.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                });

        DoctorService service = new DoctorService(repository, mapper);

        assertThrows(NotFoundException.class, () -> service.get(42L));
        assertEquals(42L, lookedUpId[0]);
    }
}
