package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplMutaGate11Test {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerUser_expiresAtIsNowPlusExpirationInSeconds() {
        ReflectionTestUtils.setField(userService, "jwtExpirationMs", 3600000L);

        RegisterRequest request = new RegisterRequest(
            "medicaluser", "medicaluser@example.com", "Password123!", "John", "Doe");
        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");

        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        LocalDateTime before = LocalDateTime.now();
        AuthResponse response = userService.registerUser(request);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response);
        LocalDateTime expiresAt = response.expiresAt();
        assertNotNull(expiresAt);

        assertFalse(expiresAt.isBefore(before.plusSeconds(3600)),
            "expiresAt should be at least now + 3600 seconds");
        assertFalse(expiresAt.isAfter(after.plusSeconds(3600)),
            "expiresAt should be at most now + 3600 seconds");
    }
}
