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
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate2Test {

    @Test
    void cancel_withNullRequest_clearsReasonStampsTimeAndReturnsMappedResponse() {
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

        Appointment appt = Appointment.builder()
                .id(77L)
                .patient(Patient.builder().id(1L).build())
                .doctor(Doctor.builder().id(5L).build())
                .startTime(LocalDateTime.now().plusDays(2))
                .status(AppointmentStatus.SCHEDULED)
                .cancelReason("stale reason")
                .build();
        when(appointmentRepository.findById(77L)).thenReturn(Optional.of(appt));

        AppointmentResponse expected = new AppointmentResponse(
                77L, 1L, "Alice", 5L, null, null, AppointmentStatus.CANCELLED, null, null, null, null);
        when(mapper.toResponse(appt)).thenReturn(expected);

        Instant before = Instant.now();
        AppointmentResponse actual = service.cancel(77L, null, caller);
        Instant after = Instant.now();

        assertThat(actual).isSameAs(expected);
        assertThat(appt.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
        assertThat(appt.getCancelReason()).isNull();
        assertThat(appt.getCancelledAt()).isNotNull();
        assertThat(appt.getCancelledAt()).isBetween(before, after);
    }
}
