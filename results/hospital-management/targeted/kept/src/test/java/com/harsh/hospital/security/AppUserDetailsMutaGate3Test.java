package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate3Test {

    @Test
    void getPassword_returnsPasswordFromUser() {
        User user = User.builder()
                .id(1L)
                .username("bob")
                .password("secret-hash")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertEquals("secret-hash", details.getPassword());
    }
}
