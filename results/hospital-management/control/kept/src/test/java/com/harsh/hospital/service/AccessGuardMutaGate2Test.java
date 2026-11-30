package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.exception.ForbiddenException;
import com.harsh.hospital.security.AppUserDetails;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AccessGuardMutaGate2Test {

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static AppUserDetails caller(String roleName, Long patientId) throws Exception {
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object role = Enum.valueOf((Class) roleType, roleName);
        return Mockito.mock(AppUserDetails.class, invocation -> {
            switch (invocation.getMethod().getName()) {
                case "getRole":
                    return role;
                case "getPatientId":
                    return patientId;
                default:
                    return null;
            }
        });
    }

    @Test
    void requirePatientAccess_enforcesOwnershipOnlyForPatients() throws Exception {
        // Patient accessing own record is allowed (equal but distinct Long instances)
        AppUserDetails patient = caller("PATIENT", Long.valueOf(1000L));
        assertDoesNotThrow(() -> AccessGuard.requirePatientAccess(patient, Long.valueOf(1000L)));

        // Patient accessing another patient's record is forbidden
        ForbiddenException other = assertThrows(ForbiddenException.class,
                () -> AccessGuard.requirePatientAccess(patient, 2000L));
        assertEquals("You can only access your own records.", other.getMessage());

        // Patient with null target is forbidden
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requirePatientAccess(patient, null));

        // Patient without a patient id is forbidden even for a non-null target
        AppUserDetails noId = caller("PATIENT", null);
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requirePatientAccess(noId, 5L));
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requirePatientAccess(noId, null));

        // Staff may access any patient, including null and mismatching ids
        for (String staffRole : new String[] {"ADMIN", "DOCTOR"}) {
            AppUserDetails staff = caller(staffRole, 1L);
            assertDoesNotThrow(() -> AccessGuard.requirePatientAccess(staff, 999L));
            assertDoesNotThrow(() -> AccessGuard.requirePatientAccess(staff, null));
        }
    }
}
