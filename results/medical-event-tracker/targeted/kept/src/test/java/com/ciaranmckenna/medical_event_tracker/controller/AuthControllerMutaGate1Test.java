package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import com.ciaranmckenna.medical_event_tracker.util.AuthenticationHelper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AuthControllerMutaGate1Test {

    private static class StubHelper extends AuthenticationHelper {
        private final User user;

        StubHelper(UserService userService, User user) {
            super(userService);
            this.user = user;
        }

        @Override
        public User getCurrentUser() {
            return user;
        }
    }

    @Test
    void deleteUserProfileDeletesCurrentUserAndReturnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        Constructor<User> ctor = User.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        User user = ctor.newInstance();

        Field idField = null;
        Class<?> c = User.class;
        while (c != null && idField == null) {
            try {
                idField = c.getDeclaredField("id");
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        idField.setAccessible(true);
        idField.set(user, id);

        List<Object> deletedIds = new ArrayList<>();
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[]{UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("deleteUser")) {
                        deletedIds.add(args[0]);
                    }
                    return null;
                });

        AuthController controller = new AuthController(userService, new StubHelper(userService, user));

        ResponseEntity<Void> response = controller.deleteUserProfile();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        assertEquals(1, deletedIds.size());
        assertEquals(id, deletedIds.get(0));
    }
}
