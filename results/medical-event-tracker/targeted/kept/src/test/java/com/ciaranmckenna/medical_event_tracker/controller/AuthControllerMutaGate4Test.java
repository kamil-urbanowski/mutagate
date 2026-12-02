package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.dto.LoginRequest;
import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import com.ciaranmckenna.medical_event_tracker.util.AuthenticationHelper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.objenesis.ObjenesisStd;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthControllerMutaGate4Test {

    private static class StubUserService implements UserService {
        RegisterRequest receivedRequest;
        final UserProfileResponse toReturn;

        StubUserService(UserProfileResponse toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public AuthResponse registerUser(RegisterRequest registerRequest) {
            throw new UnsupportedOperationException();
        }

        @Override
        public AuthResponse authenticateUser(LoginRequest loginRequest) {
            throw new UnsupportedOperationException();
        }

        @Override
        public UserProfileResponse getUserProfile(UUID userId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public UserProfileResponse updateUserProfile(UUID userId, RegisterRequest updateRequest) {
            this.receivedRequest = updateRequest;
            return toReturn;
        }

        @Override
        public void deleteUser(UUID userId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public User findByUsername(String username) {
            throw new UnsupportedOperationException();
        }

        @Override
        public User findByUsernameOrEmail(String usernameOrEmail) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean existsByUsername(String username) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean existsByEmail(String email) {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    void updateUserProfileReturnsOkResponseWithUpdatedProfileBody() {
        UserProfileResponse expected = new UserProfileResponse(
                UUID.randomUUID(), "newuser", "new@example.com", "First", "Last",
                null, true, LocalDateTime.now(), LocalDateTime.now());
        StubUserService userService = new StubUserService(expected);

        User currentUser = new ObjenesisStd().newInstance(User.class);
        AuthenticationHelper helper = new AuthenticationHelper(userService) {
            @Override
            public User getCurrentUser() {
                return currentUser;
            }
        };

        AuthController controller = new AuthController(userService, helper);
        RegisterRequest request = new RegisterRequest(
                "newuser", "new@example.com", "Password1!", "First", "Last");

        ResponseEntity<UserProfileResponse> response = controller.updateUserProfile(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        assertSame(request, userService.receivedRequest);
    }
}
