package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserServiceImplMutaGate5Test {

    @Test
    void getUserProfile_returnsProfileMatchingUser() {
        UUID id = UUID.randomUUID();
        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        user.setId(id);

        InvocationHandler repoHandler = (proxy, method, args) -> {
            if (method.getName().equals("findById")) {
                return Optional.of(user);
            }
            if (method.getName().equals("toString")) {
                return "repoProxy";
            }
            if (method.getName().equals("hashCode")) {
                return 1;
            }
            if (method.getName().equals("equals")) {
                return proxy == args[0];
            }
            throw new UnsupportedOperationException(method.getName());
        };

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
            UserRepository.class.getClassLoader(),
            new Class<?>[] {UserRepository.class},
            repoHandler);

        UserServiceImpl service = new UserServiceImpl(repository, (PasswordEncoder) null, (JwtService) null);
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 86400000L);

        UserProfileResponse response = service.getUserProfile(id);

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("medicaluser", response.username());
        assertEquals("medicaluser@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
    }
}
