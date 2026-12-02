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

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AuthControllerMutaGate3Test {

    private static class StubUserService implements UserService {
        private final UserProfileResponse profile;
        private UUID requestedId;

        StubUserService(UserProfileResponse profile) {
            this.profile = profile;
        }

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
            this.requestedId = userId;
            return profile;
        }

        @Override
        public UserProfileResponse updateUserProfile(UUID userId, RegisterRequest updateRequest) {
            return null;
        }

        @Override
        public void deleteUser(UUID userId) {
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

    private static User createUserWithId(UUID id) throws Exception {
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
        User user = (User) unsafe.allocateInstance(User.class);
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, id);
        return user;
    }

    @Test
    void getUserProfileReturnsOkResponseWithProfileFromService() throws Exception {
        UUID userId = UUID.randomUUID();
        User user = createUserWithId(userId);
        UserProfileResponse profile = new UserProfileResponse(
                userId, "jdoe", "jdoe@example.com", "John", "Doe",
                null, true, LocalDateTime.now(), LocalDateTime.now());

        StubUserService userService = new StubUserService(profile);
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
        assertSame(profile, response.getBody());
        assertEquals(userId, userService.requestedId);
    }
}
