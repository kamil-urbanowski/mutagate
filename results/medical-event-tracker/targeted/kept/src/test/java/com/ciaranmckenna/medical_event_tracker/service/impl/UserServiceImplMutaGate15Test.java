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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate15Test {

    @Test
    void updateUserProfile_setsNewUsernameOnUserAndResponse() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID userId = UUID.randomUUID();
        User user = new User("oldname", "old@example.com", "encodedPassword", "Old", "Name");
        RegisterRequest request = new RegisterRequest(
            "newname", "new@example.com", null, "NewFirst", "NewLast");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameOrEmailAndNotId("newname", "new@example.com", userId))
            .thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        UserProfileResponse response = service.updateUserProfile(userId, request);

        assertEquals("newname", user.getUsername());
        assertEquals("newname", response.username());
        assertEquals("new@example.com", response.email());
    }
}
