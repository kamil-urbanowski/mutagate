package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.dto.LoginRequest;
import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import com.ciaranmckenna.medical_event_tracker.util.AuthenticationHelper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.objenesis.ObjenesisStd;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthControllerMutaGate4Test {

    private static class StubUserService implements UserService {
        final List<UUID> requestedProfileIds = new ArrayList<>();
        UserProfileResponse profileToReturn;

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
            requestedProfileIds.add(userId);
            return profileToReturn;
        }

        @Override
        public UserProfileResponse updateUserProfile(UUID userId, RegisterRequest updateRequest) {
            throw new UnsupportedOperationException();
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

    private static User userWithId(UUID id) throws Exception {
        User user = new ObjenesisStd().newInstance(User.class);
        Class<?> c = User.class;
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == UUID.class) {
                    f.setAccessible(true);
                    f.set(user, id);
                    return user;
                }
            }
            c = c.getSuperclass();
        }
        throw new IllegalStateException("No UUID field found on User");
    }

    @Test
    void getUserProfileUsesCurrentUserIdAndPropagatesAuthenticationFailure() throws Exception {
        UUID id = UUID.randomUUID();
        User user = userWithId(id);
        assertEquals(id, user.getId());

        UserProfileResponse expected = new UserProfileResponse(
                id, "jdoe", "jdoe@example.com", "John", "Doe", null, true, null, null);

        StubUserService userService = new StubUserService();
        userService.profileToReturn = expected;

        AuthenticationHelper helper = new AuthenticationHelper(null) {
            @Override
            public User getCurrentUser() {
                return user;
            }
        };

        AuthController controller = new AuthController(userService, helper);

        ResponseEntity<UserProfileResponse> response = controller.getUserProfile();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        assertEquals(1, userService.requestedProfileIds.size());
        assertEquals(id, userService.requestedProfileIds.get(0));

        // Authentication failure must propagate unchanged and not reach the service
        AuthenticationException failure = new AuthenticationException("not authenticated");
        StubUserService untouchedService = new StubUserService();
        AuthenticationHelper failingHelper = new AuthenticationHelper(null) {
            @Override
            public User getCurrentUser() {
                throw failure;
            }
        };
        AuthController failingController = new AuthController(untouchedService, failingHelper);

        AuthenticationException thrown =
                assertThrows(AuthenticationException.class, failingController::getUserProfile);
        assertSame(failure, thrown);
        assertTrue(untouchedService.requestedProfileIds.isEmpty());
    }
}
