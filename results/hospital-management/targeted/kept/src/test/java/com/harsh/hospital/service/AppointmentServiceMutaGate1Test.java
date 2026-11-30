package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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

class AppointmentServiceMutaGate1Test {

    @Test
    void book_returnsMapperResponseForSavedAppointment() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper mapper = mock(AppointmentMapper.class);

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, mapper);

        Long patientId = 1L;
        Long doctorId = 5L;
        LocalDateTime when = LocalDateTime.now().plusDays(1);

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

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndStartTimeAndStatusNot(
                        doctorId, when, AppointmentStatus.CANCELLED))
                .thenReturn(false);

        Appointment saved = Appointment.builder()
                .id(77L)
                .patient(patient)
                .doctor(doctor)
                .startTime(when)
                .status(AppointmentStatus.SCHEDULED)
                .build();
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(saved);

        AppointmentResponse expected = new AppointmentResponse(
                77L, patientId, "Alice", doctorId, "Doc", when,
                AppointmentStatus.SCHEDULED, "checkup", null, null, null);
        when(mapper.toResponse(saved)).thenReturn(expected);

        AppointmentResponse actual =
                service.book(new AppointmentRequest(null, doctorId, when, "checkup"), caller);

        assertThat(actual).isNotNull();
        assertThat(actual).isSameAs(expected);
    }
}
