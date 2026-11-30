package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import com.harsh.hospital.dto.MeResponse;
import com.harsh.hospital.security.AppUserDetails;
import org.junit.jupiter.api.Test;

class MeControllerMutaGate1Test {

    @Test
    void meReturnsIdentityOfPrincipal() throws Exception {
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object role = roleType.getEnumConstants()[0];

        AppUserDetails user = mock(AppUserDetails.class);
        doReturn("alice").when(user).getUsername();
        doReturn(role).when(user).getRole();
        doReturn(7L).when(user).getPatientId();
        doReturn(9L).when(user).getDoctorId();

        MeResponse response = new MeController().me(user);

        assertNotNull(response);
        assertEquals("alice", response.username());
        assertEquals(((Enum<?>) role).name(), response.role());
        assertEquals(7L, response.patientId());
        assertEquals(9L, response.doctorId());
    }
}
