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

class AppointmentServiceMutaGate1Test {

    @Test
    void book_asAdmin_usesRequestPatientIdKeepsReasonAndReturnsMappedResponse() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper mapper = mock(AppointmentMapper.class);
        AppointmentService service =
                new AppointmentService(appointmentRepository, patientRepository, doctorRepository, mapper);

        AppUserDetails admin = mock(AppUserDetails.class);
        when(admin.getRole()).thenReturn(Role.ADMIN);

        Long patientId = 42L;
        Long doctorId = 7L;
        LocalDateTime when = LocalDateTime.now().plusDays(2);

        Patient patient = Patient.builder().id(patientId).build();
        Doctor doctor = Doctor.builder().id(doctorId).build();
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndStartTimeAndStatusNot(
                        doctorId, when, AppointmentStatus.CANCELLED))
                .thenReturn(false);
        when(appointmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse expected = new AppointmentResponse(
                1L, patientId, null, doctorId, null, when, AppointmentStatus.SCHEDULED,
                "follow-up", null, null, null);
        when(mapper.toResponse(any(Appointment.class))).thenReturn(expected);

        AppointmentResponse actual =
                service.book(new AppointmentRequest(patientId, doctorId, when, "follow-up"), admin);

        ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).save(captor.capture());
        Appointment saved = captor.getValue();
        assertThat(saved.getPatient()).isSameAs(patient);
        assertThat(saved.getDoctor()).isSameAs(doctor);
        assertThat(saved.getStartTime()).isEqualTo(when);
        assertThat(saved.getReason()).isEqualTo("follow-up");
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        assertThat(actual).isSameAs(expected);
        verify(mapper).toResponse(saved);
    }
}
