package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class DoctorServiceMutaGate4Test {

    private static final class StubMapper implements DoctorMapper {
        final List<Doctor> mapped = new ArrayList<>();

        @Override
        public DoctorResponse toResponse(Doctor doctor) {
            mapped.add(doctor);
            return new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@example.com", "123");
        }

        @Override
        public Doctor toEntity(DoctorRequest request) {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    void listReturnsMappedPageFromRepository() {
        Doctor doctor = new Doctor();
        Pageable pageable = PageRequest.of(0, 5);
        Pageable[] received = new Pageable[1];

        DoctorRepository repository = (DoctorRepository) Proxy.newProxyInstance(
                DoctorRepository.class.getClassLoader(),
                new Class<?>[] {DoctorRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findAll")
                            && args != null
                            && args.length == 1
                            && args[0] instanceof Pageable) {
                        received[0] = (Pageable) args[0];
                        return new PageImpl<>(List.of(doctor), (Pageable) args[0], 1);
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

        StubMapper mapper = new StubMapper();
        DoctorService service = new DoctorService(repository, mapper);

        Page<DoctorResponse> result = service.list(pageable);

        assertNotNull(result);
        assertSame(pageable, received[0]);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(
                new DoctorResponse(7L, "Dr. Who", "Cardiology", "who@example.com", "123"),
                result.getContent().get(0));
        assertEquals(1, mapper.mapped.size());
        assertSame(doctor, mapper.mapped.get(0));
    }
}
