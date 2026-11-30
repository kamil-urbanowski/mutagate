package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentRequest;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceMutaGate12Test {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private AppointmentMapper appointmentMapper;

    @Test
    void book_asAdmin_usesPatientIdFromRequest() {
        Long requestedPatientId = 7L;
        Long doctorId = 5L;
        LocalDateTime when = LocalDateTime.now().plusDays(2);

        User adminUser = User.builder()
                .id(1L)
                .username("admin")
                .password("x")
                .role(Role.ADMIN)
                .enabled(true)
                .build();
        AppUserDetails admin = new AppUserDetails(adminUser);

        when(patientRepository.findById(requestedPatientId))
                .thenReturn(Optional.of(Patient.builder().id(requestedPatientId).build()));
        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.of(Doctor.builder().id(doctorId).build()));
        when(appointmentRepository.existsByDoctorIdAndStartTimeAndStatusNot(
                        doctorId, when, AppointmentStatus.CANCELLED))
                .thenReturn(false);
        when(appointmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        service.book(new AppointmentRequest(requestedPatientId, doctorId, when, "checkup"), admin);

        ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).save(captor.capture());
        assertThat(captor.getValue().getPatient().getId()).isEqualTo(requestedPatientId);
        verify(patientRepository).findById(requestedPatientId);
    }
}
