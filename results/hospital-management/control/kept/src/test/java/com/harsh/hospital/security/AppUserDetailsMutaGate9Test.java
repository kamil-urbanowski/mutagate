package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate9Test {

    @Test
    void getUserId_returnsUserIdIndependentOfOtherIds() {
        User user = User.builder()
                .id(4242L)
                .username("bob")
                .password("pw")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertEquals(Long.valueOf(4242L), details.getUserId());
        assertNotEquals(Long.valueOf(0L), details.getUserId());

        User other = User.builder()
                .id(7L)
                .username("carol")
                .password("pw")
                .role(Role.DOCTOR)
                .enabled(true)
                .build();

        assertEquals(Long.valueOf(7L), new AppUserDetails(other).getUserId());
        assertEquals(Long.valueOf(4242L), details.getUserId());
    }
}
