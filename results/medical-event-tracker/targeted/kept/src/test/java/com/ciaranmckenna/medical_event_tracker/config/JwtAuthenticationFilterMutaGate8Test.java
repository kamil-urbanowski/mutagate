package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class JwtAuthenticationFilterMutaGate8Test {

    @SuppressWarnings("unchecked")
    private static <T> T stub(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    void bearerRequestWithNoExtractableUsernameStillContinuesFilterChain() throws Exception {
        JwtService jwtService = stub(JwtService.class, (proxy, method, args) -> null);
        UserService userService = stub(UserService.class, (proxy, method, args) -> null);

        HttpServletRequest request = stub(HttpServletRequest.class, (proxy, method, args) -> {
            if (method.getName().equals("getHeader") && "Authorization".equals(args[0])) {
                return "Bearer some.token.value";
            }
            return null;
        });
        HttpServletResponse response = stub(HttpServletResponse.class, (proxy, method, args) -> null);

        AtomicInteger calls = new AtomicInteger();
        Object[] seen = new Object[2];
        FilterChain chain = stub(FilterChain.class, (proxy, method, args) -> {
            if (method.getName().equals("doFilter")) {
                calls.incrementAndGet();
                seen[0] = args[0];
                seen[1] = args[1];
            }
            return null;
        });

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userService);
        filter.doFilterInternal(request, response, chain);

        assertEquals(1, calls.get());
        assertSame(request, seen[0]);
        assertSame(response, seen[1]);
    }
}
