package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class AppointmentServiceMutaGate10Test {

    @Test
    void list_returnsMappedPage() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper mapper = mock(AppointmentMapper.class);

        AppointmentService service =
                new AppointmentService(appointmentRepository, patientRepository, doctorRepository, mapper);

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

        Appointment appointment = Appointment.builder()
                .id(99L)
                .patient(patient)
                .doctor(Doctor.builder().id(5L).build())
                .build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<Appointment> page = new PageImpl<>(List.of(appointment), pageable, 1);
        when(appointmentRepository.findByPatientId(1L, pageable)).thenReturn(page);

        AppointmentResponse response = new AppointmentResponse(
                99L, 1L, "Alice", 5L, null, null, null, null, null, null, null);
        when(mapper.toResponse(any(Appointment.class))).thenReturn(response);

        Page<AppointmentResponse> result = service.list(caller, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).containsExactly(response);
    }
}
