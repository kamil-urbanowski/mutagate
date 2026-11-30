package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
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

class PatientServiceMutaGate2Test {

    private static class RecordingMapper implements PatientMapper {
        final Patient mappedEntity = new Patient();
        final PatientResponse mappedResponse =
                new PatientResponse(7L, "Jane Doe", "jane@example.com", "555", LocalDate.of(1990, 1, 1), "F");
        final List<Object> toEntityArgs = new ArrayList<>();
        final List<Object> toResponseArgs = new ArrayList<>();

        @Override
        public PatientResponse toResponse(Patient patient) {
            toResponseArgs.add(patient);
            return mappedResponse;
        }

        @Override
        public Patient toEntity(PatientRequest request) {
            toEntityArgs.add(request);
            return mappedEntity;
        }
    }

    @Test
    void createSavesMappedEntityAndMapsSavedResultToResponse() {
        RecordingMapper mapper = new RecordingMapper();
        Patient persisted = new Patient();
        List<Object> saveArgs = new ArrayList<>();

        PatientRepository repository = (PatientRepository) Proxy.newProxyInstance(
                PatientRepository.class.getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) {
                        saveArgs.add(args[0]);
                        return persisted;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientService service = new PatientService(repository, mapper);
        PatientRequest request =
                new PatientRequest("Jane Doe", "jane@example.com", "555", LocalDate.of(1990, 1, 1), "F");

        PatientResponse result = service.create(request);

        assertEquals(1, mapper.toEntityArgs.size());
        assertSame(request, mapper.toEntityArgs.get(0));
        assertEquals(1, saveArgs.size());
        assertSame(mapper.mappedEntity, saveArgs.get(0));
        assertNotSame(mapper.mappedEntity, persisted);
        assertEquals(1, mapper.toResponseArgs.size());
        assertSame(persisted, mapper.toResponseArgs.get(0));
        assertSame(mapper.mappedResponse, result);
    }
}
