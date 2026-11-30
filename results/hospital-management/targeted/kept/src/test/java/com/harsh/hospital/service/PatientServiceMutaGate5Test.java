package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientRequest;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class PatientServiceMutaGate5Test {

    @Test
    void listReturnsMappedPage() {
        Patient patient = new Patient();
        PatientResponse expected =
                new PatientResponse(7L, "Jane Doe", "jane@example.com", "555", LocalDate.of(1990, 1, 1), "F");

        PatientRepository repository = (PatientRepository) Proxy.newProxyInstance(
                PatientRepository.class.getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findAll")
                            && args != null
                            && args.length == 1
                            && args[0] instanceof Pageable) {
                        Pageable p = (Pageable) args[0];
                        return new PageImpl<>(List.of(patient), p, 1);
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "repositoryStub";
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientMapper mapper = new PatientMapper() {
            @Override
            public PatientResponse toResponse(Patient p) {
                return p == patient ? expected : null;
            }

            @Override
            public Patient toEntity(PatientRequest request) {
                throw new UnsupportedOperationException();
            }
        };

        PatientService service = new PatientService(repository, mapper);

        Page<PatientResponse> result = service.list(PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(expected, result.getContent().get(0));
    }
}
