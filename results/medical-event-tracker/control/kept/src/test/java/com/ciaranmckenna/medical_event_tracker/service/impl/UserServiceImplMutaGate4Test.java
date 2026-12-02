package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate4Test {

    @Test
    void deleteUser_disablesExistingUserAndSavesIt_andThrowsWhenNotFound() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID userId = UUID.randomUUID();
        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        user.setEnabled(true);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        service.deleteUser(userId);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertSame(user, captor.getValue());
        assertFalse(captor.getValue().getEnabled());

        UUID missingId = UUID.randomUUID();
        when(userRepository.findById(missingId)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.deleteUser(missingId)
        );
        assertEquals("User not found", ex.getMessage());
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.argThat(u -> u != user));
    }
}
