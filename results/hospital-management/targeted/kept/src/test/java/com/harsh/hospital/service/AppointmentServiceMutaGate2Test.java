package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.CancelRequest;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate2Test {

    @Test
    void cancel_rejectsCallerWhoDoesNotOwnAppointment_andLeavesItUntouched() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper appointmentMapper = mock(AppointmentMapper.class);
        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        Appointment appt = Appointment.builder()
                .id(99L)
                .patient(Patient.builder().id(2L).build())
                .doctor(Doctor.builder().id(5L).build())
                .startTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.SCHEDULED)
                .build();
        when(appointmentRepository.findById(99L)).thenReturn(Optional.of(appt));

        Patient otherPatient = Patient.builder().id(1L).fullName("Alice").build();
        User user = User.builder()
                .id(10L)
                .username("alice")
                .password("x")
                .role(Role.PATIENT)
                .enabled(true)
                .patient(otherPatient)
                .build();
        AppUserDetails caller = new AppUserDetails(user);

        assertThatThrownBy(() -> service.cancel(99L, new CancelRequest("not mine"), caller))
                .isInstanceOf(RuntimeException.class);

        assertThat(appt.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        assertThat(appt.getCancelledAt()).isNull();
        assertThat(appt.getCancelReason()).isNull();
    }
}
