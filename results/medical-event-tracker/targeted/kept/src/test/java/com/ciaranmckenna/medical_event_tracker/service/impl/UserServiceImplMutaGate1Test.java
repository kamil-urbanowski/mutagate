package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.dto.LoginRequest;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplMutaGate1Test {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void authenticateUser_expirationIsExpirationMsConvertedToSeconds() {
        ReflectionTestUtils.setField(userService, "jwtExpirationMs", 86400000L);

        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        when(userRepository.findByUsernameOrEmail(anyString(), anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        LocalDateTime before = LocalDateTime.now();
        AuthResponse response = userService.authenticateUser(new LoginRequest("medicaluser", "Password123!"));
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response.expiresAt());
        LocalDateTime lowerBound = before.plusSeconds(86400);
        LocalDateTime upperBound = after.plusSeconds(86400);
        assertFalse(response.expiresAt().isBefore(lowerBound), "expiresAt too early: " + response.expiresAt());
        assertFalse(response.expiresAt().isAfter(upperBound), "expiresAt too late: " + response.expiresAt());
    }
}
