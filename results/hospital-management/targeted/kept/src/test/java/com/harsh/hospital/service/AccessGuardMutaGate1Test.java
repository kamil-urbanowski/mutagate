package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.harsh.hospital.exception.ForbiddenException;
import com.harsh.hospital.security.AppUserDetails;
import org.junit.jupiter.api.Test;

class AccessGuardMutaGate1Test {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void doctorAccessOnlyToOwnAppointments() throws Exception {
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object doctorRole = Enum.valueOf((Class) roleType, "DOCTOR");

        AppUserDetails caller = mock(AppUserDetails.class, invocation -> {
            switch (invocation.getMethod().getName()) {
                case "getRole":
                    return doctorRole;
                case "getDoctorId":
                    return 7L;
                default:
                    return null;
            }
        });

        // Matching doctor id: allowed (the negated condition would throw here).
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(caller, 1L, 7L));

        // Different doctor id: forbidden.
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(caller, 1L, 8L));

        // Null doctor id: forbidden.
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(caller, 1L, null));
    }
}
