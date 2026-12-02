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
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataLoaderMutaGate10Test {

    @Test
    void runSavesFourFullyPopulatedUsers() throws Exception {
        List<User> saved = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {UserRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "count":
                            return 0L;
                        case "save":
                            saved.add((User) args[0]);
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "UserRepositoryStub";
                        default:
                            return null;
                    }
                });

        PasswordEncoder encoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "encoded:" + rawPassword;
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return encode(rawPassword).equals(encodedPassword);
            }
        };

        new DataLoader(repository, encoder).run();

        assertEquals(4, saved.size());
        for (User u : saved) {
            assertNotNull(u);
            assertEquals("encoded:Password123!", u.getPassword());
            assertEquals(Boolean.TRUE, u.getEnabled());
            assertNotNull(u.getCreatedAt());
            assertNotNull(u.getUpdatedAt());
        }

        User first = saved.get(0);
        assertEquals("testuser", first.getUsername());
        assertEquals("test@example.com", first.getEmail());
        assertEquals("Test", first.getFirstName());
        assertEquals("User", first.getLastName());
        assertEquals(User.Role.PRIMARY_USER, first.getRole());

        User second = saved.get(1);
        assertEquals("admin", second.getUsername());
        assertEquals(User.Role.ADMIN, second.getRole());

        User third = saved.get(2);
        assertEquals("doctor", third.getUsername());
        assertEquals(User.Role.SECONDARY_USER, third.getRole());

        User fourth = saved.get(3);
        assertEquals("primaryuser", fourth.getUsername());
        assertTrue(fourth.getRole() == User.Role.PRIMARY_USER);
    }
}
