package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationDosageServiceImplMutaGate5Test {

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @InjectMocks
    private MedicationDosageServiceImpl medicationDosageService;

    @Test
    void getMedicationDosagesByPatientIdAndMedicationId_returnsRepositoryResult() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        MedicationDosage first = new MedicationDosage();
        first.setId(UUID.randomUUID());
        MedicationDosage second = new MedicationDosage();
        second.setId(UUID.randomUUID());
        List<MedicationDosage> expected = Arrays.asList(first, second);

        when(medicationDosageRepository.findByPatientIdAndMedicationId(patientId, medicationId))
                .thenReturn(expected);

        List<MedicationDosage> result =
                medicationDosageService.getMedicationDosagesByPatientIdAndMedicationId(patientId, medicationId);

        assertThat(result).containsExactly(first, second);
        verify(medicationDosageRepository).findByPatientIdAndMedicationId(patientId, medicationId);
    }
}
