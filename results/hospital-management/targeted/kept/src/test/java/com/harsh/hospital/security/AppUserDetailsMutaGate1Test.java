package com.harsh.hospital.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class AppUserDetailsMutaGate1Test {

    @Test
    void getAuthorities_returnsSingleRolePrefixedAuthority() {
        User user = User.builder()
                .id(1L)
                .username("doc")
                .password("pw")
                .role(Role.DOCTOR)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        List<String> authorities = details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        assertThat(authorities).containsExactly("ROLE_DOCTOR");
    }
}
