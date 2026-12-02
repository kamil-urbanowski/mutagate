package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationDosageServiceImplMutaGate4Test {

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @Test
    void getMedicationDosagesByPatientIdAndDateRange_returnsRepositoryResult() {
        MedicationDosageServiceImpl service = new MedicationDosageServiceImpl(medicationDosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 2, 0, 0);

        MedicationDosage dosage = new MedicationDosage(patientId, medicationId,
                LocalDateTime.of(2024, 1, 1, 12, 0), new BigDecimal("5.0"), "mg", DosageSchedule.AM);
        List<MedicationDosage> expected = List.of(dosage);

        when(medicationDosageRepository.findByPatientIdAndAdministrationTimeBetween(patientId, start, end))
                .thenReturn(expected);

        List<MedicationDosage> result = service.getMedicationDosagesByPatientIdAndDateRange(patientId, start, end);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(dosage);
        verify(medicationDosageRepository).findByPatientIdAndAdministrationTimeBetween(patientId, start, end);
    }
}
