package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate4Test {

    @Test
    void getUserId_returnsIdOfUserPassedToConstructor() {
        User user = User.builder()
                .id(42L)
                .username("bob")
                .password("pw")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertEquals(Long.valueOf(42L), details.getUserId());
    }
}
