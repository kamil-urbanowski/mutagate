package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.exception.ForbiddenException;
import com.harsh.hospital.security.AppUserDetails;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

class AccessGuardMutaGate2Test {

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static AppUserDetails doctor(Long doctorId) throws Exception {
        Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) uf.get(null);
        AppUserDetails details = (AppUserDetails) unsafe.allocateInstance(AppUserDetails.class);
        boolean roleSet = false;
        boolean doctorIdSet = false;
        for (Field f : AppUserDetails.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (f.getType().isEnum() && f.getType().getSimpleName().equals("Role")) {
                f.setAccessible(true);
                f.set(details, Enum.valueOf((Class) f.getType(), "DOCTOR"));
                roleSet = true;
            } else if (f.getName().equals("doctorId") && f.getType() == Long.class) {
                f.setAccessible(true);
                f.set(details, doctorId);
                doctorIdSet = true;
            }
        }
        if (!roleSet || !doctorIdSet) {
            throw new IllegalStateException("Could not configure AppUserDetails fields");
        }
        return details;
    }

    @Test
    void doctorMayAccessOwnAppointmentsButNotOthers() throws Exception {
        AppUserDetails caller = doctor(5L);

        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(caller, 99L, 5L));

        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(caller, 99L, 6L));
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(caller, 99L, null));
    }
}
