package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplMutaGate20Test {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void updateUserProfile_returnsProfileOfSavedUser() {
        UUID userId = UUID.randomUUID();
        User existing = new User("olduser", "old@example.com", "oldEncoded", "Old", "Name");
        RegisterRequest request = new RegisterRequest(
            "newuser", "new@example.com", "", "Jane", "Smith");

        when(userRepository.findById(userId)).thenReturn(Optional.of(existing));
        when(userRepository.existsByUsernameOrEmailAndNotId("newuser", "new@example.com", userId))
            .thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfileResponse response = userService.updateUserProfile(userId, request);

        assertNotNull(response);
        assertEquals("newuser", response.username());
        assertEquals("new@example.com", response.email());
        assertEquals("Jane", response.firstName());
        assertEquals("Smith", response.lastName());
    }
}
