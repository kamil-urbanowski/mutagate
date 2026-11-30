package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.exception.ForbiddenException;
import com.harsh.hospital.security.AppUserDetails;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AccessGuardMutaGate3Test {

    @Test
    void patientMayOnlyAccessOwnRecords() throws Exception {
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object patientRole = Arrays.stream(roleType.getEnumConstants())
                .filter(e -> ((Enum<?>) e).name().equals("PATIENT"))
                .findFirst()
                .orElseThrow();

        AppUserDetails caller = Mockito.mock(AppUserDetails.class);
        Mockito.doReturn(patientRole).when(caller).getRole();
        Mockito.doReturn(5L).when(caller).getPatientId();

        // Own record: must be allowed
        assertDoesNotThrow(() -> AccessGuard.requirePatientAccess(caller, 5L));

        // Someone else's record: must be forbidden
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requirePatientAccess(caller, 6L));

        // Null patient id: must be forbidden
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requirePatientAccess(caller, null));
    }
}
