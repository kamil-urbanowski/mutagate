package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.LoginRequest;
import com.harsh.hospital.service.AuthService;
import org.junit.jupiter.api.Test;

class AuthControllerMutaGate1Test {

    private static class StubAuthService extends AuthService {
        private final AuthResponse response;
        private LoginRequest received;

        StubAuthService(AuthResponse response) {
            super(null, null, null, null, null);
            this.response = response;
        }

        @Override
        public AuthResponse login(LoginRequest request) {
            this.received = request;
            return response;
        }
    }

    @Test
    void loginReturnsResponseFromAuthService() {
        AuthResponse expected = AuthResponse.bearer("jwt-token", "alice", "PATIENT");
        StubAuthService service = new StubAuthService(expected);
        AuthController controller = new AuthController(service);
        LoginRequest request = new LoginRequest("alice", "secret123");

        AuthResponse actual = controller.login(request);

        assertNotNull(actual);
        assertSame(expected, actual);
        assertSame(request, service.received);
        assertEquals("jwt-token", actual.token());
        assertEquals("alice", actual.username());
        assertEquals("PATIENT", actual.role());
    }
}
