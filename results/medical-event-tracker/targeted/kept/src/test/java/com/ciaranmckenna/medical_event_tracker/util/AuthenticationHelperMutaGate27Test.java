package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate27Test {

    @Test
    void ownsPatientReturnsTrueForOwnerAndFalseForOtherUser() {
        UUID ownerId = UUID.randomUUID();

        User currentUser = new User();
        currentUser.setId(ownerId);
        currentUser.setUsername("alice");

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        return currentUser;
                    }
                    return null;
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));

            User sameIdUser = new User();
            sameIdUser.setId(ownerId);
            Patient ownedPatient = new Patient();
            ownedPatient.setUser(sameIdUser);

            User otherUser = new User();
            otherUser.setId(UUID.randomUUID());
            Patient otherPatient = new Patient();
            otherPatient.setUser(otherUser);

            assertTrue(helper.ownsPatient(ownedPatient));
            assertFalse(helper.ownsPatient(otherPatient));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
