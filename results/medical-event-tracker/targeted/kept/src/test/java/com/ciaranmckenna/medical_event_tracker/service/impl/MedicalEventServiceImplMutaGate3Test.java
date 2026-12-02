package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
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
class MedicalEventServiceImplMutaGate3Test {

    @Mock
    private MedicalEventRepository medicalEventRepository;

    @InjectMocks
    private MedicalEventServiceImpl medicalEventService;

    @Test
    void getMedicalEventsByPatientIdAndSeverity_returnsRepositoryResult() {
        UUID patientId = UUID.randomUUID();

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setTitle("Severe Event");
        event.setSeverity(MedicalEventSeverity.SEVERE);
        event.setCategory(MedicalEventCategory.SYMPTOM);

        List<MedicalEvent> events = List.of(event);
        when(medicalEventRepository.findByPatientIdAndSeverity(patientId, MedicalEventSeverity.SEVERE))
                .thenReturn(events);

        List<MedicalEvent> result =
                medicalEventService.getMedicalEventsByPatientIdAndSeverity(patientId, MedicalEventSeverity.SEVERE);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(event);
        verify(medicalEventRepository).findByPatientIdAndSeverity(patientId, MedicalEventSeverity.SEVERE);
    }
}
