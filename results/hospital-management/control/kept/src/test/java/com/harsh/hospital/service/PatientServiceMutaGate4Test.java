package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientRequest;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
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

class PatientServiceMutaGate4Test {

    @Test
    void listPassesPageableToRepositoryAndMapsEachElementPreservingPagingMetadata() {
        Patient first = new Patient();
        Patient second = new Patient();
        PatientResponse firstResponse = new PatientResponse(1L, "First", null, null, null, null);
        PatientResponse secondResponse = new PatientResponse(2L, "Second", null, null, null, null);

        Map<Patient, PatientResponse> responses = new IdentityHashMap<>();
        responses.put(first, firstResponse);
        responses.put(second, secondResponse);

        Pageable pageable = PageRequest.of(1, 2);
        List<Pageable> received = new ArrayList<>();

        PatientRepository repository = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findAll")
                            && args != null
                            && args.length == 1
                            && args[0] instanceof Pageable) {
                        received.add((Pageable) args[0]);
                        return new PageImpl<>(List.of(first, second), (Pageable) args[0], 5);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientMapper mapper = new PatientMapper() {
            @Override
            public PatientResponse toResponse(Patient patient) {
                return responses.get(patient);
            }

            @Override
            public Patient toEntity(PatientRequest request) {
                throw new UnsupportedOperationException();
            }
        };

        PatientService service = new PatientService(repository, mapper);

        Page<PatientResponse> result = service.list(pageable);

        assertEquals(1, received.size());
        assertSame(pageable, received.get(0));
        assertEquals(2, result.getContent().size());
        assertSame(firstResponse, result.getContent().get(0));
        assertSame(secondResponse, result.getContent().get(1));
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());
    }
}
