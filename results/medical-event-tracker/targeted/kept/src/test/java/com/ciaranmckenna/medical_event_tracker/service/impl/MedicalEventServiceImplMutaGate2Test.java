package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicalEventServiceImplMutaGate2Test {

    @Mock
    private MedicalEventRepository medicalEventRepository;

    @InjectMocks
    private MedicalEventServiceImpl medicalEventService;

    @Test
    void getMedicalEventsByPatientIdAndMedicationId_returnsRepositoryResult() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setMedicationId(medicationId);
        event.setTitle("Dose");

        List<MedicalEvent> events = List.of(event);
        when(medicalEventRepository.findByPatientIdAndMedicationId(patientId, medicationId))
                .thenReturn(events);

        List<MedicalEvent> result =
                medicalEventService.getMedicalEventsByPatientIdAndMedicationId(patientId, medicationId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(event);
        verify(medicalEventRepository).findByPatientIdAndMedicationId(patientId, medicationId);
    }
}
