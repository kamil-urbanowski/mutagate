package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

class UserServiceImplMutaGate7Test {

    @Test
    void findByUsernameOrEmail_returnsUserAndPassesSameValueForBothArguments_thenThrowsWhenMissing() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        User user = new User("medicaluser", "medicaluser@example.com", "encoded", "John", "Doe");
        when(userRepository.findByUsernameOrEmail("medicaluser@example.com", "medicaluser@example.com"))
            .thenReturn(Optional.of(user));
        when(userRepository.findByUsernameOrEmail("missing", "missing"))
            .thenReturn(Optional.empty());

        User found = service.findByUsernameOrEmail("medicaluser@example.com");
        assertSame(user, found);

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.findByUsernameOrEmail("missing")
        );
        assertEquals("User not found", ex.getMessage());

        verify(userRepository).findByUsernameOrEmail("medicaluser@example.com", "medicaluser@example.com");
        verify(userRepository).findByUsernameOrEmail("missing", "missing");
        verifyNoMoreInteractions(userRepository);
        verifyNoMoreInteractions(passwordEncoder, jwtService);
    }
}
