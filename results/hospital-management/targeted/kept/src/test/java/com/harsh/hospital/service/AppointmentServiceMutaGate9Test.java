package com.harsh.hospital.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate9Test {

    @Test
    void get_throwsNotFoundException_whenAppointmentMissing() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper appointmentMapper = mock(AppointmentMapper.class);

        when(appointmentRepository.findById(404L)).thenReturn(Optional.empty());

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        assertThatThrownBy(() -> service.get(404L, null))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Appointment");
    }
}
