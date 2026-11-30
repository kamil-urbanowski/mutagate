package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtAuthenticationFilterMutaGate7Test {

    @Test
    void filterAlwaysPassesRequestAndResponseDownTheChain() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(null, null);

        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> null);
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class},
                (proxy, method, args) -> null);

        List<Object[]> calls = new ArrayList<>();
        FilterChain chain = (ServletRequest req, ServletResponse res) ->
                calls.add(new Object[] {req, res});

        filter.doFilterInternal(request, response, chain);

        assertEquals(1, calls.size());
        assertSame(request, calls.get(0)[0]);
        assertSame(response, calls.get(0)[1]);
    }
}
