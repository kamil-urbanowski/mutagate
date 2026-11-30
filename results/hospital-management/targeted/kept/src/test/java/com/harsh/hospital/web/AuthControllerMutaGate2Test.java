package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.LoginRequest;
import com.harsh.hospital.dto.AuthDtos.RegisterRequest;
import com.harsh.hospital.service.AuthService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AuthControllerMutaGate2Test {

    private static class StubAuthService extends AuthService {
        RegisterRequest received;
        final AuthResponse toReturn = AuthResponse.bearer("tok-123", "alice", "PATIENT");

        StubAuthService() {
            super(null, null, null, null, null);
        }

        @Override
        public AuthResponse register(RegisterRequest request) {
            this.received = request;
            return toReturn;
        }

        @Override
        public AuthResponse login(LoginRequest request) {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    void registerReturnsServiceResponse() {
        StubAuthService service = new StubAuthService();
        AuthController controller = new AuthController(service);
        RegisterRequest request = new RegisterRequest(
                "alice", "password123", "Alice Smith", "alice@example.com",
                "555-1234", LocalDate.of(1990, 1, 1), "F");

        AuthResponse response = controller.register(request);

        assertNotNull(response);
        assertSame(service.toReturn, response);
        assertSame(request, service.received);
        assertEquals("tok-123", response.token());
        assertEquals("alice", response.username());
    }
}
