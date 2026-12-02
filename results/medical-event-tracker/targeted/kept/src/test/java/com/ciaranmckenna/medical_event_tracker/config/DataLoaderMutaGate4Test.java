package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataLoaderMutaGate4Test {

    @Test
    void runSavesUsersWithFirstNamesSet() throws Exception {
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

        PasswordEncoder encoder = (PasswordEncoder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PasswordEncoder.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "encode":
                            return "encoded";
                        case "matches":
                        case "upgradeEncoding":
                            return false;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "EncoderStub";
                        default:
                            return null;
                    }
                });

        new DataLoader(repository, encoder).run();

        assertEquals(4, saved.size());
        assertEquals("Test", saved.get(0).getFirstName());
        assertEquals("Admin", saved.get(1).getFirstName());
        assertEquals("Dr. Jane", saved.get(2).getFirstName());
        assertEquals("Primary", saved.get(3).getFirstName());
    }
}
