package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataLoaderMutaGate2Test {

    private static class RecordingEncoder implements PasswordEncoder {
        final List<String> encoded = new ArrayList<>();

        @Override
        public String encode(CharSequence rawPassword) {
            encoded.add(rawPassword.toString());
            return "ENC:" + rawPassword;
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return false;
        }
    }

    @Test
    void runSeedsFourUsersWithEncodedPasswordWhenRepositoryIsEmpty() throws Exception {
        List<User> saved = new ArrayList<>();
        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "count":
                            return (long) saved.size();
                        case "save":
                            saved.add((User) args[0]);
                            return args[0];
                        default:
                            return null;
                    }
                });
        RecordingEncoder encoder = new RecordingEncoder();

        new DataLoader(repository, encoder).run();

        assertEquals(List.of("Password123!"), encoder.encoded);
        assertEquals(4, saved.size());

        String[] usernames = {"testuser", "admin", "doctor", "primaryuser"};
        String[] emails = {"test@example.com", "admin@example.com", "doctor@example.com", "primaryuser@example.com"};
        String[] firstNames = {"Test", "Admin", "Dr. Jane", "Primary"};
        String[] lastNames = {"User", "User", "Smith", "User"};
        User.Role[] roles = {User.Role.PRIMARY_USER, User.Role.ADMIN, User.Role.SECONDARY_USER, User.Role.PRIMARY_USER};

        for (int i = 0; i < 4; i++) {
            User u = saved.get(i);
            assertEquals(usernames[i], u.getUsername());
            assertEquals(emails[i], u.getEmail());
            assertEquals("ENC:Password123!", u.getPassword());
            assertEquals(firstNames[i], u.getFirstName());
            assertEquals(lastNames[i], u.getLastName());
            assertEquals(roles[i], u.getRole());
            assertTrue(u.getEnabled());
            assertNull(u.getId());
            assertNotNull(u.getCreatedAt());
            assertNotNull(u.getUpdatedAt());
        }
    }
}
