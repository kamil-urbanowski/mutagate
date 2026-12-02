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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate2Test {

    @Test
    void updateUserProfile_updatesFieldsAndKeepsPasswordWhenBlank() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID id = UUID.randomUUID();
        User user = new User("olduser", "old@example.com", "oldEncoded", "Old", "Name");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameOrEmailAndNotId("newuser", "new@example.com", id)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RegisterRequest request = new RegisterRequest("newuser", "new@example.com", "   ", "Newfirst", "Newlast");

        UserProfileResponse response = service.updateUserProfile(id, request);

        assertEquals("newuser", response.username());
        assertEquals("new@example.com", response.email());
        assertEquals("Newfirst", response.firstName());
        assertEquals("Newlast", response.lastName());
        assertEquals("newuser", user.getUsername());
        assertEquals("new@example.com", user.getEmail());
        assertEquals("Newfirst", user.getFirstName());
        assertEquals("Newlast", user.getLastName());
        assertEquals("oldEncoded", user.getPassword());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository).save(user);
    }
}
