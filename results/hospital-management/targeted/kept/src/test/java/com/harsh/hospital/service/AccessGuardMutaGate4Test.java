package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import com.harsh.hospital.exception.ForbiddenException;
import com.harsh.hospital.security.AppUserDetails;
import org.junit.jupiter.api.Test;

class AccessGuardMutaGate4Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void patientMayAccessOnlyOwnRecords() throws Exception {
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object patientRole = Enum.valueOf((Class) roleType, "PATIENT");

        AppUserDetails caller = mock(AppUserDetails.class);
        doReturn(patientRole).when(caller).getRole();
        doReturn(5L).when(caller).getPatientId();

        assertDoesNotThrow(() -> AccessGuard.requirePatientAccess(caller, 5L));
        assertThrows(ForbiddenException.class, () -> AccessGuard.requirePatientAccess(caller, 6L));
        assertThrows(ForbiddenException.class, () -> AccessGuard.requirePatientAccess(caller, null));
    }
}
