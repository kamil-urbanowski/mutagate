package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate5Test {

    @Test
    void getUsername_returnsUsernameFromUser() {
        User user = User.builder()
                .id(1L)
                .username("alice")
                .password("secret")
                .role(Role.PATIENT)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertEquals("alice", details.getUsername());
    }
}
