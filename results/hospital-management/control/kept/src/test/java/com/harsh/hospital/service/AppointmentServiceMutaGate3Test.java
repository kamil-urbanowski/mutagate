package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceMutaGate3Test {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private AppointmentMapper appointmentMapper;
    @Mock private AppUserDetails doctorCaller;
    @Mock private AppUserDetails adminCaller;

    private static AppointmentResponse response(long id) {
        return new AppointmentResponse(
                id, null, null, null, null, null, AppointmentStatus.SCHEDULED, null, null, null, null);
    }

    @Test
    void list_forDoctorAndAdmin_usesRoleScopedQueryAndMapsContent() {
        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);
        Pageable pageable = PageRequest.of(0, 10);

        Appointment a1 = Appointment.builder().id(1L).build();
        Appointment a2 = Appointment.builder().id(2L).build();
        AppointmentResponse r1 = response(1L);
        AppointmentResponse r2 = response(2L);
        when(appointmentMapper.toResponse(a1)).thenReturn(r1);
        when(appointmentMapper.toResponse(a2)).thenReturn(r2);

        // Doctor
        when(doctorCaller.getRole()).thenReturn(Role.DOCTOR);
        when(doctorCaller.getDoctorId()).thenReturn(5L);
        when(appointmentRepository.findByDoctorId(5L, pageable))
                .thenReturn(new PageImpl<>(List.of(a1, a2), pageable, 2));

        Page<AppointmentResponse> doctorResult = service.list(doctorCaller, pageable);

        assertThat(doctorResult.getContent()).containsExactly(r1, r2);
        assertThat(doctorResult.getTotalElements()).isEqualTo(2);
        verify(appointmentRepository).findByDoctorId(5L, pageable);
        verify(appointmentRepository, never()).findByPatientId(any(), any());
        verify(appointmentRepository, never()).findAll(pageable);

        // Admin
        when(adminCaller.getRole()).thenReturn(Role.ADMIN);
        when(appointmentRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(a2), pageable, 1));

        Page<AppointmentResponse> adminResult = service.list(adminCaller, pageable);

        assertThat(adminResult.getContent()).containsExactly(r2);
        assertThat(adminResult.getTotalElements()).isEqualTo(1);
        verify(appointmentRepository).findAll(pageable);
        verify(appointmentRepository, never()).findByPatientId(any(), any());
    }
}
