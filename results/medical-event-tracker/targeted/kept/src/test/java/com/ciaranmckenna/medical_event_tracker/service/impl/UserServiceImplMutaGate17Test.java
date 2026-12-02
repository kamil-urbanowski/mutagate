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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate17Test {

    @Test
    void updateUserProfile_updatesFirstName() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID userId = UUID.randomUUID();
        User user = new User("olduser", "old@example.com", "encoded", "OldFirst", "OldLast");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameOrEmailAndNotId(anyString(), anyString(), any(UUID.class)))
            .thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RegisterRequest request = new RegisterRequest(
            "newuser", "new@example.com", null, "NewFirst", "NewLast");

        UserProfileResponse response = service.updateUserProfile(userId, request);

        assertEquals("NewFirst", response.firstName());
        assertEquals("NewFirst", user.getFirstName());
    }
}
