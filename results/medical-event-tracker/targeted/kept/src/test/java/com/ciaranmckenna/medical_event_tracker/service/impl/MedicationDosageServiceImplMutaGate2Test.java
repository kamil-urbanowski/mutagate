package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationDosageServiceImplMutaGate2Test {

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @InjectMocks
    private MedicationDosageServiceImpl medicationDosageService;

    @Test
    void getAverageDosageAmount_returnsRepositoryValue() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        BigDecimal expected = new BigDecimal("12.75");
        when(medicationDosageRepository.getAverageDosageAmount(patientId, medicationId))
                .thenReturn(expected);

        BigDecimal result = medicationDosageService.getAverageDosageAmount(patientId, medicationId);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(expected);
        verify(medicationDosageRepository).getAverageDosageAmount(patientId, medicationId);
    }
}
