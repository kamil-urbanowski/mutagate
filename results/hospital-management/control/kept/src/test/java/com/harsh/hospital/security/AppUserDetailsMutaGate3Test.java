package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate3Test {

    @Test
    void getPassword_returnsExactPasswordFromUser_andIsUnchangedByLaterUserMutation() {
        User user = User.builder()
                .id(1L)
                .username("bob")
                .password("$2a$10$hashedPasswordValue")
                .role(Role.DOCTOR)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertEquals("$2a$10$hashedPasswordValue", details.getPassword());

        user.setPassword("changed");

        assertEquals("$2a$10$hashedPasswordValue", details.getPassword());
    }
}
