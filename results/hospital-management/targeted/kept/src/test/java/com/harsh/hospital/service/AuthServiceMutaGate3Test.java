package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.RegisterRequest;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.repository.UserRepository;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.security.JwtService;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceMutaGate3Test {

    static class StubJwtService extends JwtService {
        StubJwtService() {
            super(null);
        }

        @Override
        public String generateToken(AppUserDetails user) {
            return "token-for-" + user.getUsername();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T repo(Class<T> type, boolean exists) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] {type},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "existsByUsername":
                            return exists;
                        case "save":
                            return args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    @Test
    void registerReturnsBearerResponseForNewPatient() {
        JwtService jwt = new ObjenesisStd().newInstance(StubJwtService.class);
        PasswordEncoder encoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence raw) {
                return "enc:" + raw;
            }

            @Override
            public boolean matches(CharSequence raw, String encoded) {
                return encoded.equals("enc:" + raw);
            }
        };

        AuthService service = new AuthService(
                null,
                jwt,
                repo(UserRepository.class, false),
                repo(PatientRepository.class, false),
                encoder);

        RegisterRequest request = new RegisterRequest(
                "alice01",
                "password123",
                "Alice Smith",
                "alice@example.com",
                "555-1234",
                LocalDate.of(1990, 1, 1),
                "F");

        AuthResponse response = service.register(request);

        assertNotNull(response);
        assertEquals("token-for-alice01", response.token());
        assertEquals("alice01", response.username());
        assertEquals("PATIENT", response.role());
    }
}
