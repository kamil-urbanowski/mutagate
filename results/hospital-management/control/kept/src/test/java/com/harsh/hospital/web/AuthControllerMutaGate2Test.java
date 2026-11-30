package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.LoginRequest;
import com.harsh.hospital.dto.AuthDtos.RegisterRequest;
import com.harsh.hospital.service.AuthService;
import org.junit.jupiter.api.Test;

class AuthControllerMutaGate2Test {

    private static class RecordingAuthService extends AuthService {
        LoginRequest receivedLogin;
        int loginCalls;
        int registerCalls;
        final AuthResponse toReturn;

        RecordingAuthService(AuthResponse toReturn) {
            super(null, null, null, null, null);
            this.toReturn = toReturn;
        }

        @Override
        public AuthResponse login(LoginRequest request) {
            loginCalls++;
            receivedLogin = request;
            return toReturn;
        }

        @Override
        public AuthResponse register(RegisterRequest request) {
            registerCalls++;
            return null;
        }
    }

    @Test
    void loginDelegatesRequestToServiceAndReturnsItsResponse() {
        AuthResponse expected = AuthResponse.bearer("jwt-token-123", "alice", "PATIENT");
        RecordingAuthService service = new RecordingAuthService(expected);
        AuthController controller = new AuthController(service);
        LoginRequest request = new LoginRequest("alice", "secret-pass");

        AuthResponse actual = controller.login(request);

        assertSame(expected, actual);
        assertSame(request, service.receivedLogin);
        assertEquals(1, service.loginCalls);
        assertEquals(0, service.registerCalls);
    }
}
