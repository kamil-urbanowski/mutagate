package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataLoaderMutaGate6Test {

    @Test
    void run_assignsExpectedRoleToEachSeededUser() throws Exception {
        List<User> saved = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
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
                            return "UserRepositoryProxy";
                        default:
                            return null;
                    }
                });

        PasswordEncoder encoder = (PasswordEncoder) Proxy.newProxyInstance(
                PasswordEncoder.class.getClassLoader(),
                new Class<?>[]{PasswordEncoder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("encode")) {
                        return "encoded-" + args[0];
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "PasswordEncoderProxy";
                    }
                    return null;
                });

        new DataLoader(repository, encoder).run();

        Map<String, User.Role> rolesByUsername = new HashMap<>();
        for (User user : saved) {
            rolesByUsername.put(user.getUsername(), user.getRole());
        }

        assertEquals(4, saved.size());
        assertEquals(User.Role.PRIMARY_USER, rolesByUsername.get("testuser"));
        assertEquals(User.Role.ADMIN, rolesByUsername.get("admin"));
        assertEquals(User.Role.SECONDARY_USER, rolesByUsername.get("doctor"));
        assertEquals(User.Role.PRIMARY_USER, rolesByUsername.get("primaryuser"));
    }
}
