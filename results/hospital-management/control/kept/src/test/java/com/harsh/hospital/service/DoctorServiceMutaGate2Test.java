package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DoctorServiceMutaGate2Test {

    private static class RecordingMapper implements DoctorMapper {
        final Doctor mappedEntity = new Doctor();
        final DoctorResponse response = new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@x.com", "123");
        final List<DoctorRequest> toEntityArgs = new ArrayList<>();
        final List<Doctor> toResponseArgs = new ArrayList<>();

        @Override
        public DoctorResponse toResponse(Doctor doctor) {
            toResponseArgs.add(doctor);
            return response;
        }

        @Override
        public Doctor toEntity(DoctorRequest request) {
            toEntityArgs.add(request);
            return mappedEntity;
        }
    }

    @Test
    void createSavesMappedEntityAndMapsTheSavedResultToResponse() {
        List<Object> savedArgs = new ArrayList<>();
        Doctor savedResult = new Doctor();

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                DoctorRepository.class.getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) {
                        savedArgs.add(args[0]);
                        return savedResult;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        RecordingMapper mapper = new RecordingMapper();
        DoctorService service = new DoctorService(repository, mapper);

        DoctorRequest request = new DoctorRequest("Dr. Who", "Cardiology", "who@x.com", "123");
        DoctorResponse result = service.create(request);

        assertEquals(1, mapper.toEntityArgs.size());
        assertSame(request, mapper.toEntityArgs.get(0));

        assertEquals(1, savedArgs.size());
        assertSame(mapper.mappedEntity, savedArgs.get(0));

        assertEquals(1, mapper.toResponseArgs.size());
        assertSame(savedResult, mapper.toResponseArgs.get(0));
        assertNotSame(mapper.mappedEntity, mapper.toResponseArgs.get(0));

        assertSame(mapper.response, result);
    }
}
