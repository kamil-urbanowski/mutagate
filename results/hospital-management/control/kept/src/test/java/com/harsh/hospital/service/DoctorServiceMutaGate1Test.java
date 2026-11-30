package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.dto.DoctorDtos.DoctorRequest;
import com.harsh.hospital.dto.DoctorDtos.DoctorResponse;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.DoctorMapper;
import com.harsh.hospital.repository.DoctorRepository;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DoctorServiceMutaGate1Test {

    private static class RecordingMapper implements DoctorMapper {
        final List<Doctor> mapped = new ArrayList<>();
        final DoctorResponse responseToReturn;

        RecordingMapper(DoctorResponse responseToReturn) {
            this.responseToReturn = responseToReturn;
        }

        @Override
        public DoctorResponse toResponse(Doctor doctor) {
            mapped.add(doctor);
            return responseToReturn;
        }

        @Override
        public Doctor toEntity(DoctorRequest request) {
            throw new UnsupportedOperationException();
        }
    }

    private static DoctorRepository repositoryWith(Map<Long, Doctor> store, List<Object> lookups) {
        return (DoctorRepository) Proxy.newProxyInstance(
                DoctorRepository.class.getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findById")) {
                        lookups.add(args[0]);
                        return Optional.ofNullable(store.get((Long) args[0]));
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    void getReturnsMappedDoctorWhenFoundAndThrowsNotFoundOtherwise() {
        Doctor doctor = new Doctor();
        Map<Long, Doctor> store = new HashMap<>();
        store.put(7L, doctor);
        List<Object> lookups = new ArrayList<>();

        DoctorResponse expected = new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@example.com", "123");
        RecordingMapper mapper = new RecordingMapper(expected);
        DoctorService service = new DoctorService(repositoryWith(store, lookups), mapper);

        DoctorResponse actual = service.get(7L);

        assertSame(expected, actual);
        assertEquals(1, mapper.mapped.size());
        assertSame(doctor, mapper.mapped.get(0));
        assertEquals(List.of(7L), lookups);

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.get(99L));
        assertEquals(NotFoundException.of("Doctor", 99L).getMessage(), ex.getMessage());
        assertEquals(List.of(7L, 99L), lookups);
        assertTrue(mapper.mapped.size() == 1, "mapper must not be called when doctor is missing");
    }
}
