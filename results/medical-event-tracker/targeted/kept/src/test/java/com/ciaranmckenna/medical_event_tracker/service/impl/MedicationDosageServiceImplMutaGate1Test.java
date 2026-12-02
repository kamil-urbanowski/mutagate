package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationDosageServiceImplMutaGate1Test {

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @InjectMocks
    private MedicationDosageServiceImpl medicationDosageService;

    @Test
    void countDosagesByPatientIdAndSchedule_returnsRepositoryCount() {
        UUID patientId = UUID.randomUUID();
        when(medicationDosageRepository.countByPatientIdAndSchedule(patientId, DosageSchedule.PM))
                .thenReturn(7L);

        long result = medicationDosageService.countDosagesByPatientIdAndSchedule(patientId, DosageSchedule.PM);

        assertThat(result).isEqualTo(7L);
        verify(medicationDosageRepository).countByPatientIdAndSchedule(patientId, DosageSchedule.PM);
    }
}
