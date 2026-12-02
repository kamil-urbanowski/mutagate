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
class MedicalEventServiceImplMutaGate4Test {

    @Mock
    private MedicalEventRepository medicalEventRepository;

    @InjectMocks
    private MedicalEventServiceImpl medicalEventService;

    @Test
    void searchMedicalEventsByPatientId_returnsRepositoryResult() {
        UUID patientId = UUID.randomUUID();
        String searchText = "headache";

        MedicalEvent event = new MedicalEvent();
        event.setId(UUID.randomUUID());
        event.setPatientId(patientId);
        event.setTitle("Headache");

        List<MedicalEvent> expected = List.of(event);
        when(medicalEventRepository.findByPatientIdAndTitleOrDescriptionContaining(patientId, searchText))
                .thenReturn(expected);

        List<MedicalEvent> result = medicalEventService.searchMedicalEventsByPatientId(patientId, searchText);

        assertThat(result).isNotEmpty().containsExactly(event);
        verify(medicalEventRepository).findByPatientIdAndTitleOrDescriptionContaining(patientId, searchText);
    }
}
