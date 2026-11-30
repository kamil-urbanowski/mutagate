package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.RegisterRequest;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.repository.UserRepository;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.security.JwtService;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceMutaGate1Test {

    static class StubJwtService extends JwtService {
        AppUserDetails received;

        StubJwtService() {
            super(null);
        }

        @Override
        public String generateToken(AppUserDetails user) {
            this.received = user;
            return "token-for-" + user.getUsername();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, (p, m, args) -> {
                    switch (m.getName()) {
                        case "hashCode":
                            return System.identityHashCode(p);
                        case "equals":
                            return p == args[0];
                        case "toString":
                            return "proxy";
                        default:
                            return handler.invoke(p, m, args);
                    }
                });
    }

    @Test
    void registerSavesPatientThenEncodedPatientUserAndIssuesToken() {
        List<Object> saved = new ArrayList<>();

        UserRepository userRepository = proxy(UserRepository.class, (p, m, args) -> {
            if (m.getName().equals("existsByUsername")) {
                return false;
            }
            if (m.getName().equals("save")) {
                saved.add(args[0]);
                return args[0];
            }
            throw new UnsupportedOperationException(m.getName());
        });
        PatientRepository patientRepository = proxy(PatientRepository.class, (p, m, args) -> {
            if (m.getName().equals("save")) {
                saved.add(args[0]);
                return args[0];
            }
            throw new UnsupportedOperationException(m.getName());
        });
        PasswordEncoder encoder = proxy(PasswordEncoder.class, (p, m, args) -> {
            if (m.getName().equals("encode")) {
                return "ENC:" + args[0];
            }
            throw new UnsupportedOperationException(m.getName());
        });
        StubJwtService jwt = new ObjenesisStd().newInstance(StubJwtService.class);

        AuthService service = new AuthService(null, jwt, userRepository, patientRepository, encoder);

        LocalDate dob = LocalDate.of(1990, 5, 17);
        RegisterRequest request = new RegisterRequest(
                "alice", "secret-pass-1", "Alice Smith", "alice@example.com", "555-0100", dob, "F");

        AuthResponse response = service.register(request);

        assertEquals(2, saved.size());
        assertTrue(saved.get(0) instanceof Patient);
        assertTrue(saved.get(1) instanceof User);

        Patient patient = (Patient) saved.get(0);
        assertEquals("Alice Smith", patient.getFullName());
        assertEquals("alice@example.com", patient.getEmail());
        assertEquals("555-0100", patient.getPhone());
        assertEquals(dob, patient.getDateOfBirth());
        assertEquals("F", patient.getGender());

        User user = (User) saved.get(1);
        assertEquals("alice", user.getUsername());
        assertEquals("ENC:secret-pass-1", user.getPassword());
        assertNotEquals("secret-pass-1", user.getPassword());
        assertEquals(Role.PATIENT, user.getRole());
        assertSame(patient, user.getPatient());

        assertNotNull(jwt.received);
        assertEquals("alice", jwt.received.getUsername());
        assertEquals(Role.PATIENT, jwt.received.getRole());
        assertTrue(jwt.received.isEnabled());

        assertEquals("token-for-alice", response.token());
        assertEquals("alice", response.username());
        assertEquals("PATIENT", response.role());
    }
}
