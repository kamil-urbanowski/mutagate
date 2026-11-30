package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DoctorServiceMutaGate2Test {

    @Test
    void getReturnsMappedResponseForExistingDoctor() {
        Doctor doctor = new Doctor();
        DoctorResponse expected =
                new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@example.com", "123");

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                DoctorRepository.class.getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findById")) {
                        return Optional.of(doctor);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        DoctorMapper mapper = new DoctorMapper() {
            @Override
            public DoctorResponse toResponse(Doctor d) {
                return d == doctor ? expected : null;
            }

            @Override
            public Doctor toEntity(DoctorRequest request) {
                throw new UnsupportedOperationException();
            }
        };

        DoctorService service = new DoctorService(repository, mapper);

        DoctorResponse actual = service.get(7L);

        assertNotNull(actual);
        assertSame(expected, actual);
    }
}
