package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PatientServiceMutaGate4Test {

    static class AdminCaller extends AppUserDetails {
        AdminCaller() {
            super(new User());
        }

        @Override
        public Role getRole() {
            return Role.ADMIN;
        }
    }

    @Test
    void getThrowsNotFoundExceptionWhenPatientMissing() {
        PatientRepository repository = (PatientRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findById")) {
                        return Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        PatientMapper mapper = (PatientMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PatientMapper.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                });

        PatientService service = new PatientService(repository, mapper);

        assertThrows(NotFoundException.class, () -> service.get(42L, new AdminCaller()));
    }
}
