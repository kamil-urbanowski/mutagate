package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceMutaGate5Test {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private AppointmentMapper appointmentMapper;

    @Test
    void get_returnsMappedResponseForOwner_andThrowsNotFoundForMissingId() {
        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        Patient patient = Patient.builder().id(1L).fullName("Alice").build();
        User user = User.builder()
                .id(10L)
                .username("alice")
                .password("x")
                .role(Role.PATIENT)
                .enabled(true)
                .patient(patient)
                .build();
        AppUserDetails caller = new AppUserDetails(user);

        Appointment appt = Appointment.builder()
                .id(77L)
                .patient(patient)
                .doctor(Doctor.builder().id(5L).build())
                .startTime(LocalDateTime.now().plusDays(2))
                .status(AppointmentStatus.SCHEDULED)
                .build();
        AppointmentResponse expected = new AppointmentResponse(
                77L, 1L, "Alice", 5L, "Dr X", appt.getStartTime(),
                AppointmentStatus.SCHEDULED, null, null, null, null);

        when(appointmentRepository.findById(77L)).thenReturn(Optional.of(appt));
        when(appointmentMapper.toResponse(appt)).thenReturn(expected);

        AppointmentResponse actual = service.get(77L, caller);

        assertThat(actual).isSameAs(expected);
        verify(appointmentMapper).toResponse(appt);

        when(appointmentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(404L, caller))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(patientRepository, doctorRepository);
    }
}
