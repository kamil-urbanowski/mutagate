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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationHelperMutaGate6Test {

    private static UserService userServiceReturning(User user) {
        return (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[] {UserService.class},
                (proxy, method, args) -> "findByUsername".equals(method.getName()) ? user : null);
    }

    private static User newUser(String username) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);
        return user;
    }

    @Test
    void requirePatientOwnershipAllowsOwnerAndRejectsOthersAndNull() {
        User current = newUser("alice");
        User other = newUser("bob");

        Patient ownPatient = new Patient("Amy", "Smith", LocalDate.of(2010, 1, 1), Patient.Gender.FEMALE, current);
        Patient otherPatient = new Patient("Ben", "Jones", LocalDate.of(2012, 2, 2), Patient.Gender.MALE, other);

        AuthenticationHelper helper = new AuthenticationHelper(userServiceReturning(current));

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            "alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_PRIMARY_USER"))));

            assertDoesNotThrow(() -> helper.requirePatientOwnership(ownPatient));

            AuthenticationException foreign = assertThrows(AuthenticationException.class,
                    () -> helper.requirePatientOwnership(otherPatient));
            assertEquals("Access denied: patient belongs to another user", foreign.getMessage());

            AuthenticationException nullCase = assertThrows(AuthenticationException.class,
                    () -> helper.requirePatientOwnership(null));
            assertEquals("Access denied: patient belongs to another user", nullCase.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
