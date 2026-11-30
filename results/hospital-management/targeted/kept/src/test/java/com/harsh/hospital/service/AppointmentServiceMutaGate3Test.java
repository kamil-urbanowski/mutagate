package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentResponse;
import com.harsh.hospital.dto.AppointmentDtos.CancelRequest;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate3Test {

    @Test
    void cancel_returnsMapperResponse() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper mapper = mock(AppointmentMapper.class);

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, mapper);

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
                .id(99L)
                .patient(patient)
                .doctor(Doctor.builder().id(5L).build())
                .startTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.SCHEDULED)
                .build();
        when(appointmentRepository.findById(99L)).thenReturn(Optional.of(appt));

        AppointmentResponse expected = new AppointmentResponse(
                99L, 1L, "Alice", 5L, "Doc", appt.getStartTime(),
                AppointmentStatus.CANCELLED, null, null, null, "why");
        when(mapper.toResponse(appt)).thenReturn(expected);

        AppointmentResponse actual = service.cancel(99L, new CancelRequest("why"), caller);

        assertThat(actual).isSameAs(expected);
        assertThat(appt.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    }
}
