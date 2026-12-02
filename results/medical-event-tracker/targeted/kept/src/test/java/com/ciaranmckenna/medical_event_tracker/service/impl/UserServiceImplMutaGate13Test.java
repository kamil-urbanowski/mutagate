package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate13Test {

    @Test
    void updateUserProfile_withNonBlankPassword_encodesAndStoresPassword() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID userId = UUID.randomUUID();
        User user = new User("olduser", "old@example.com", "oldEncoded", "Old", "Name");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameOrEmailAndNotId("newuser", "new@example.com", userId))
            .thenReturn(false);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("newEncoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RegisterRequest request = new RegisterRequest(
            "newuser", "new@example.com", "NewPassword123!", "New", "Person");

        UserProfileResponse response = service.updateUserProfile(userId, request);

        assertNotNull(response);
        assertEquals("newuser", response.username());
        assertEquals("newEncoded", user.getPassword());
        verify(passwordEncoder).encode("NewPassword123!");
    }
}
