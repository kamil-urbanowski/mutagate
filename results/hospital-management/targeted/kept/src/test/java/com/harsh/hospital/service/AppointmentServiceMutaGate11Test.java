package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Appointment;
import com.harsh.hospital.domain.AppointmentStatus;
import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.dto.AppointmentDtos.AppointmentRequest;
import com.harsh.hospital.exception.BusinessRuleException;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.security.AppUserDetails;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AppointmentServiceMutaGate11Test {

    private static final Long PATIENT_ID = 1L;
    private static final Long DOCTOR_ID = 5L;

    @Test
    void adminBooking_requiresPatientId_andUsesItWhenPresent() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper appointmentMapper = mock(AppointmentMapper.class);
        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        AppUserDetails admin = mock(AppUserDetails.class);
        when(admin.getRole()).thenReturn(Role.ADMIN);

        LocalDateTime when = LocalDateTime.now().plusDays(1);

        // Admin without patientId -> business rule violation
        assertThatThrownBy(() -> service.book(
                        new AppointmentRequest(null, DOCTOR_ID, when, "checkup"), admin))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("patientId is required");
        verify(appointmentRepository, never()).save(any());

        // Admin with patientId -> booking proceeds for that patient
        when(patientRepository.findById(PATIENT_ID))
                .thenReturn(Optional.of(Patient.builder().id(PATIENT_ID).build()));
        when(doctorRepository.findById(DOCTOR_ID))
                .thenReturn(Optional.of(Doctor.builder().id(DOCTOR_ID).build()));
        when(appointmentRepository.existsByDoctorIdAndStartTimeAndStatusNot(
                        DOCTOR_ID, when, AppointmentStatus.CANCELLED))
                .thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.book(new AppointmentRequest(PATIENT_ID, DOCTOR_ID, when, "checkup"), admin);

        ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).save(captor.capture());
        assertThat(captor.getValue().getPatient().getId()).isEqualTo(PATIENT_ID);
        assertThat(captor.getValue().getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
    }
}
