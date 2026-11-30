package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class AppUserDetailsMutaGate2Test {

    @Test
    void getAuthorities_returnsSingleRolePrefixedAuthorityForEachRole() {
        for (Role role : Role.values()) {
            User user = User.builder()
                    .id(1L)
                    .username("user-" + role.name())
                    .password("pw")
                    .role(role)
                    .enabled(true)
                    .build();

            AppUserDetails details = new AppUserDetails(user);
            Collection<? extends GrantedAuthority> authorities = details.getAuthorities();

            assertEquals(1, authorities.size());
            List<String> names = new ArrayList<>();
            for (GrantedAuthority a : authorities) {
                names.add(a.getAuthority());
            }
            assertTrue(names.contains("ROLE_" + role.name()));
            assertEquals("ROLE_" + role.name(), names.get(0));
        }
    }
}
