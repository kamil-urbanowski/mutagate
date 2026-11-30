package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class DoctorServiceMutaGate4Test {

    @Test
    void listPassesPageableToRepositoryAndMapsEachDoctorPreservingPagingMetadata() {
        Doctor first = new Doctor();
        Doctor second = new Doctor();
        DoctorResponse firstResponse = new DoctorResponse(10L, "Alice A", "Cardiology", "a@x.com", "111");
        DoctorResponse secondResponse = new DoctorResponse(20L, "Bob B", "Neurology", "b@x.com", "222");

        Map<Doctor, DoctorResponse> responses = new IdentityHashMap<>();
        responses.put(first, firstResponse);
        responses.put(second, secondResponse);

        Pageable pageable = PageRequest.of(1, 2);
        List<Pageable> receivedPageables = new ArrayList<>();

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                DoctorRepository.class.getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findAll")
                            && method.getParameterCount() == 1
                            && method.getParameterTypes()[0] == Pageable.class) {
                        receivedPageables.add((Pageable) args[0]);
                        return new PageImpl<>(List.of(first, second), (Pageable) args[0], 5);
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "DoctorRepositoryStub";
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        List<Doctor> mappedInOrder = new ArrayList<>();
        DoctorMapper mapper = new DoctorMapper() {
            @Override
            public DoctorResponse toResponse(Doctor doctor) {
                mappedInOrder.add(doctor);
                return responses.get(doctor);
            }

            @Override
            public Doctor toEntity(DoctorRequest request) {
                throw new UnsupportedOperationException();
            }
        };

        DoctorService service = new DoctorService(repository, mapper);

        Page<DoctorResponse> result = service.list(pageable);

        assertEquals(1, receivedPageables.size());
        assertSame(pageable, receivedPageables.get(0));
        assertEquals(List.of(firstResponse, secondResponse), result.getContent());
        assertEquals(2, mappedInOrder.size());
        assertSame(first, mappedInOrder.get(0));
        assertSame(second, mappedInOrder.get(1));
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());
    }
}
