package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.exception.AuthenticationException;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate30Test {

    @Test
    void requirePatientOwnershipAllowsOwnerAndRejectsOtherUser() {
        User currentUser = new User("alice", "alice@example.com", "pw", "Alice", "Smith");
        currentUser.setId(UUID.randomUUID());

        User otherUser = new User("bob", "bob@example.com", "pw", "Bob", "Jones");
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

        Patient ownPatient = new Patient("Pat", "One", LocalDate.of(2000, 1, 1), Patient.Gender.MALE, currentUser);
        Patient otherPatient = new Patient("Pat", "Two", LocalDate.of(2001, 2, 2), Patient.Gender.FEMALE, otherUser);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));

            assertDoesNotThrow(() -> helper.requirePatientOwnership(ownPatient));

            AuthenticationException ex = assertThrows(AuthenticationException.class,
                    () -> helper.requirePatientOwnership(otherPatient));
            org.junit.jupiter.api.Assertions.assertEquals(
                    "Access denied: patient belongs to another user", ex.getMessage());

            assertThrows(AuthenticationException.class, () -> helper.requirePatientOwnership(null));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
