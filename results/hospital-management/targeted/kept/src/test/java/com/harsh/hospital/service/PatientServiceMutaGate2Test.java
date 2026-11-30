package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.mapper.PatientMapper;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PatientServiceMutaGate2Test {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void getRejectsPatientReadingAnotherPatientsProfile() throws Exception {
        PatientRepository repository = mock(PatientRepository.class);
        PatientMapper mapper = mock(PatientMapper.class);

        // The record exists and could be mapped, so only the access guard can stop the call.
        when(repository.findById(1L)).thenReturn(Optional.of(new Patient()));
        when(mapper.toResponse(any(Patient.class)))
                .thenReturn(new PatientResponse(1L, "Other Person", null, null, null, null));

        // Caller is a PATIENT whose own patient id (2) differs from the requested id (1).
        AppUserDetails caller = mock(AppUserDetails.class);
        Class<?> roleType = AppUserDetails.class.getMethod("getRole").getReturnType();
        Object patientRole = Enum.valueOf((Class) roleType, "PATIENT");
        doReturn(patientRole).when(caller).getRole();
        doReturn(2L).when(caller).getPatientId();
        doReturn(100L).when(caller).getUserId();

        PatientService service = new PatientService(repository, mapper);

        assertThrows(RuntimeException.class, () -> service.get(1L, caller));
    }
}
