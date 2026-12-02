package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataLoaderMutaGate13Test {

    @Test
    void runLoadsTestUsersIntoEmptyRepository() throws Exception {
        List<User> saved = new ArrayList<>();

        InvocationHandler repoHandler = (proxy, method, args) -> {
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
                    return "stubRepository";
                default:
                    return null;
            }
        };
        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{UserRepository.class}, repoHandler);

        InvocationHandler encoderHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "encode":
                    return "encoded:" + args[0];
                case "matches":
                case "upgradeEncoding":
                    return false;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                case "toString":
                    return "stubEncoder";
                default:
                    return null;
            }
        };
        PasswordEncoder encoder = (PasswordEncoder) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{PasswordEncoder.class}, encoderHandler);

        new DataLoader(repository, encoder).run();

        assertEquals(4, saved.size());
        assertEquals("testuser", saved.get(0).getUsername());
        assertEquals("admin", saved.get(1).getUsername());
        assertEquals(User.Role.ADMIN, saved.get(1).getRole());
        assertEquals("doctor", saved.get(2).getUsername());
        assertEquals("primaryuser", saved.get(3).getUsername());
        assertEquals("encoded:Password123!", saved.get(0).getPassword());
    }
}
