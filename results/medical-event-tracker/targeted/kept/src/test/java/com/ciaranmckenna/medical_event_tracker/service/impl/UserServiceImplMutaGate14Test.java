package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate14Test {

    @Test
    void updateUserProfile_encodesPasswordOnlyWhenProvided() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID userId = UUID.randomUUID();

        // Case 1: a real password is supplied -> it must be encoded and set
        User user1 = new User("olduser", "old@example.com", "oldEncoded", "Old", "Name");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userRepository.existsByUsernameOrEmailAndNotId(anyString(), anyString(), any(UUID.class)))
            .thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode("NewPassword1!")).thenReturn("newEncoded");

        RegisterRequest withPassword = new RegisterRequest(
            "newuser", "new@example.com", "NewPassword1!", "John", "Doe");
        service.updateUserProfile(userId, withPassword);

        assertEquals("newEncoded", user1.getPassword());
        verify(passwordEncoder, times(1)).encode("NewPassword1!");

        // Case 2: null password -> must not be encoded, password unchanged
        User user2 = new User("olduser", "old@example.com", "keepEncoded", "Old", "Name");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user2));

        RegisterRequest withoutPassword = new RegisterRequest(
            "newuser", "new@example.com", null, "John", "Doe");
        service.updateUserProfile(userId, withoutPassword);

        assertEquals("keepEncoded", user2.getPassword());
        verify(passwordEncoder, times(1)).encode(anyString());
        verify(passwordEncoder, never()).encode(null);
    }
}
