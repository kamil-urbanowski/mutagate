package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentRequest;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AppointmentServiceMutaGate4Test {

    @Test
    void constructor_wiresEachDependencyToItsOwnRole() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper appointmentMapper = mock(AppointmentMapper.class);

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        Long patientId = 1L;
        Long doctorId = 5L;
        LocalDateTime when = LocalDateTime.now().plusDays(2);

        Patient patient = Patient.builder().id(patientId).fullName("Alice").build();
        Doctor doctor = Doctor.builder().id(doctorId).build();
        User user = User.builder()
                .id(10L)
                .username("alice")
                .password("x")
                .role(Role.PATIENT)
                .enabled(true)
                .patient(patient)
                .build();
        AppUserDetails caller = new AppUserDetails(user);

        AppointmentResponse expected = new AppointmentResponse(
                77L, patientId, "Alice", doctorId, "Doc", when,
                AppointmentStatus.SCHEDULED, "checkup", null, null, null);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndStartTimeAndStatusNot(
                        doctorId, when, AppointmentStatus.CANCELLED))
                .thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(appointmentMapper.toResponse(any(Appointment.class))).thenReturn(expected);

        AppointmentResponse actual =
                service.book(new AppointmentRequest(null, doctorId, when, "checkup"), caller);

        assertThat(actual).isSameAs(expected);

        ArgumentCaptor<Appointment> saved = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).save(saved.capture());
        assertThat(saved.getValue().getPatient()).isSameAs(patient);
        assertThat(saved.getValue().getDoctor()).isSameAs(doctor);
        assertThat(saved.getValue().getStartTime()).isEqualTo(when);
        assertThat(saved.getValue().getReason()).isEqualTo("checkup");

        verify(patientRepository).findById(patientId);
        verify(doctorRepository).findById(doctorId);
        verify(appointmentMapper).toResponse(saved.getValue());
    }
}
