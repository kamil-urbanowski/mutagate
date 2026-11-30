package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.harsh.hospital.dto.AppointmentDtos.CancelRequest;
import com.harsh.hospital.exception.NotFoundException;
import com.harsh.hospital.mapper.AppointmentMapper;
import com.harsh.hospital.repository.AppointmentRepository;
import com.harsh.hospital.repository.DoctorRepository;
import com.harsh.hospital.repository.PatientRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppointmentServiceMutaGate8Test {

    @Test
    void cancel_throwsNotFoundException_whenAppointmentMissing() {
        AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        AppointmentMapper appointmentMapper = mock(AppointmentMapper.class);

        AppointmentService service = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, appointmentMapper);

        when(appointmentRepository.findById(404L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> service.cancel(404L, new CancelRequest("reason"), null));

        assertEquals(NotFoundException.of("Appointment", 404L).getMessage(), ex.getMessage());
    }
}
