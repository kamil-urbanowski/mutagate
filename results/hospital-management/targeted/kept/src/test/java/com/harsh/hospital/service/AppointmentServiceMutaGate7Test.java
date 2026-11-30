package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentRequest;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate7Test {

    @Test
    void book_throwsNotFoundException_whenDoctorDoesNotExist() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper appointmentMapper = mock(AppointmentMapper.class);

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        Long patientId = 1L;
        Long doctorId = 404L;

        Patient patient = Patient.builder().id(patientId).fullName("Alice").build();
        User user = User.builder()
                .id(10L)
                .username("alice")
                .password("x")
                .role(Role.PATIENT)
                .enabled(true)
                .patient(patient)
                .build();
        AppUserDetails caller = new AppUserDetails(user);

        LocalDateTime when = LocalDateTime.now().plusDays(1);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.book(
                        new AppointmentRequest(null, doctorId, when, "checkup"), caller))
                .isInstanceOf(NotFoundException.class);

        verify(appointmentRepository, never()).save(any());
    }
}
