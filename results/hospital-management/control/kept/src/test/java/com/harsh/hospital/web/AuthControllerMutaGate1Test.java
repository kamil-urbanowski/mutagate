package com.harsh.hospital.web;

import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.LoginRequest;
import com.harsh.hospital.dto.AuthDtos.RegisterRequest;
import com.harsh.hospital.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AuthControllerMutaGate1Test {

    static class RecordingAuthService extends AuthService {
        final List<RegisterRequest> registered = new ArrayList<>();
        final List<LoginRequest> logins = new ArrayList<>();
        final AuthResponse registerResult = AuthResponse.bearer("tok-123", "newuser", "PATIENT");

        RecordingAuthService() {
            super(null, null, null, null, null);
        }

        @Override
        public AuthResponse register(RegisterRequest request) {
            registered.add(request);
            return registerResult;
        }

        @Override
        public AuthResponse login(LoginRequest request) {
            logins.add(request);
            return null;
        }
    }

    @Test
    void registerDelegatesToServiceReturnsItsResponseAndIsMarkedCreated() throws Exception {
        RecordingAuthService service = new RecordingAuthService();
        AuthController controller = new AuthController(service);

        RegisterRequest request = new RegisterRequest(
                "newuser", "password123", "New User", "new@example.com",
                "555-0100", LocalDate.of(1990, 1, 1), "F");

        AuthResponse response = controller.register(request);

        assertSame(service.registerResult, response);
        assertEquals(1, service.registered.size());
        assertSame(request, service.registered.get(0));
        assertEquals(0, service.logins.size());

        Method method = AuthController.class.getMethod("register", RegisterRequest.class);
        ResponseStatus status = method.getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.CREATED, status.value());
    }
}
