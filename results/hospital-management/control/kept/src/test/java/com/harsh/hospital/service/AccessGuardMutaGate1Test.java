package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.exception.ForbiddenException;
import com.harsh.hospital.security.AppUserDetails;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AccessGuardMutaGate1Test {

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static AppUserDetails caller(String roleName, Long patientId, Long doctorId) throws Exception {
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object role = Enum.valueOf((Class) roleType, roleName);
        AppUserDetails mock = Mockito.mock(AppUserDetails.class);
        Mockito.when((Object) mock.getRole()).thenReturn(role);
        Mockito.when(mock.getPatientId()).thenReturn(patientId);
        Mockito.when(mock.getDoctorId()).thenReturn(doctorId);
        return mock;
    }

    @Test
    void appointmentAccessDependsOnRoleAndRelevantId() throws Exception {
        // ADMIN: always allowed, regardless of ids (including null)
        AppUserDetails admin = caller("ADMIN", 1L, 2L);
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(admin, 99L, 98L));
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(admin, null, null));

        // DOCTOR: only doctorId matters
        AppUserDetails doctor = caller("DOCTOR", 5L, 7L);
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(doctor, 999L, 7L));
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(doctor, null, 7L));
        ForbiddenException docMismatch = assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(doctor, 5L, 8L));
        assertEquals("You can only access your own appointments.", docMismatch.getMessage());
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(doctor, 5L, null));

        // DOCTOR with no doctorId on the caller and null on the appointment is still denied
        AppUserDetails doctorNoId = caller("DOCTOR", null, null);
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(doctorNoId, null, null));

        // PATIENT: only patientId matters
        AppUserDetails patient = caller("PATIENT", 5L, 7L);
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(patient, 5L, 999L));
        assertDoesNotThrow(() -> AccessGuard.requireAppointmentAccess(patient, 5L, null));
        ForbiddenException patMismatch = assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(patient, 6L, 7L));
        assertEquals("You can only access your own appointments.", patMismatch.getMessage());
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(patient, null, 7L));

        // PATIENT with no patientId on the caller and null on the appointment is still denied
        AppUserDetails patientNoId = caller("PATIENT", null, null);
        assertThrows(ForbiddenException.class,
                () -> AccessGuard.requireAppointmentAccess(patientNoId, null, null));
    }
}
