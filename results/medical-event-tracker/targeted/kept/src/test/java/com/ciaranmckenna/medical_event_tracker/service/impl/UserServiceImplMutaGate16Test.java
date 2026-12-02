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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate16Test {

    @Test
    void updateUserProfile_updatesEmail() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID id = UUID.randomUUID();
        User user = new User("olduser", "old@example.com", "encoded", "Old", "Name");
        user.setId(id);

        RegisterRequest request = new RegisterRequest(
            "newuser", "new@example.com", null, "John", "Doe");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameOrEmailAndNotId("newuser", "new@example.com", id))
            .thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfileResponse response = service.updateUserProfile(id, request);

        assertEquals("new@example.com", response.email());
        assertEquals("new@example.com", user.getEmail());
    }
}
