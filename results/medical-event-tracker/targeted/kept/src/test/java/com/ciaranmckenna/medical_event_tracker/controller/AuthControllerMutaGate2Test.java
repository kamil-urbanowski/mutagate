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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AuthControllerMutaGate2Test {

    private static class StubUserService implements UserService {
        int deleteCalls = 0;

        @Override
        public AuthResponse registerUser(RegisterRequest registerRequest) {
            return null;
        }

        @Override
        public AuthResponse authenticateUser(LoginRequest loginRequest) {
            return null;
        }

        @Override
        public UserProfileResponse getUserProfile(UUID userId) {
            return null;
        }

        @Override
        public UserProfileResponse updateUserProfile(UUID userId, RegisterRequest updateRequest) {
            return null;
        }

        @Override
        public void deleteUser(UUID userId) {
            deleteCalls++;
        }

        @Override
        public User findByUsername(String username) {
            return null;
        }

        @Override
        public User findByUsernameOrEmail(String usernameOrEmail) {
            return null;
        }

        @Override
        public boolean existsByUsername(String username) {
            return false;
        }

        @Override
        public boolean existsByEmail(String email) {
            return false;
        }
    }

    private static class StubAuthenticationHelper extends AuthenticationHelper {
        private final User user;

        StubAuthenticationHelper(UserService userService, User user) {
            super(userService);
            this.user = user;
        }

        @Override
        public User getCurrentUser() {
            return user;
        }
    }

    @Test
    void deleteUserProfileReturnsNoContentResponse() {
        StubUserService userService = new StubUserService();
        User user = new ObjenesisStd().newInstance(User.class);
        AuthenticationHelper helper = new StubAuthenticationHelper(userService, user);
        AuthController controller = new AuthController(userService, helper);

        ResponseEntity<Void> response = controller.deleteUserProfile();

        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        assertEquals(1, userService.deleteCalls);
    }
}
