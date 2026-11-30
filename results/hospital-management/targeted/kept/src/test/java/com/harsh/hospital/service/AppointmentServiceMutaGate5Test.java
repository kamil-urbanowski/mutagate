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
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate5Test {

    @Test
    void get_returnsMappedResponse_forOwningPatient() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper mapper = mock(AppointmentMapper.class);

        AppointmentService service =
                new AppointmentService(appointmentRepository, patientRepository, doctorRepository, mapper);

        Patient patient = Patient.builder().id(1L).fullName("Alice").build();
        Doctor doctor = Doctor.builder().id(5L).build();
        Appointment appt = Appointment.builder()
                .id(99L)
                .patient(patient)
                .doctor(doctor)
                .startTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.SCHEDULED)
                .build();
        when(appointmentRepository.findById(99L)).thenReturn(Optional.of(appt));

        AppointmentResponse expected = new AppointmentResponse(
                99L, 1L, "Alice", 5L, null, appt.getStartTime(),
                AppointmentStatus.SCHEDULED, null, null, null, null);
        when(mapper.toResponse(appt)).thenReturn(expected);

        User user = User.builder()
                .id(10L)
                .username("alice")
                .password("x")
                .role(Role.PATIENT)
                .enabled(true)
                .patient(patient)
                .build();
        AppUserDetails caller = new AppUserDetails(user);

        AppointmentResponse actual = service.get(99L, caller);

        assertThat(actual).isNotNull();
        assertThat(actual).isSameAs(expected);
    }
}
