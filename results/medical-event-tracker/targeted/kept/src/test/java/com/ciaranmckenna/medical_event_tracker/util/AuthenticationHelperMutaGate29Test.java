package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate29Test {

    @Test
    void ownsPatientReturnsTrueOnlyForOwnPatient() {
        User currentUser = new User("alice", "alice@example.com", "pw", "Alice", "A");
        currentUser.setId(UUID.randomUUID());

        User otherUser = new User("bob", "bob@example.com", "pw", "Bob", "B");
        otherUser.setId(UUID.randomUUID());

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        return currentUser;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        Patient ownPatient = new Patient("Own", "Patient", LocalDate.of(2000, 1, 1),
                Patient.Gender.OTHER, currentUser);
        Patient otherPatient = new Patient("Other", "Patient", LocalDate.of(2000, 1, 1),
                Patient.Gender.OTHER, otherUser);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw",
                            List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));

            assertTrue(helper.ownsPatient(ownPatient));
            assertFalse(helper.ownsPatient(otherPatient));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
