package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationDosageServiceImplMutaGate7Test {

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @Test
    void getMedicationDosagesByPatientIdAndMedicationId_delegatesWithArgumentOrderAndReturnsRepositoryList() {
        MedicationDosageServiceImpl service = new MedicationDosageServiceImpl(medicationDosageRepository);

        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        MedicationDosage first = new MedicationDosage();
        first.setId(UUID.randomUUID());
        MedicationDosage second = new MedicationDosage();
        second.setId(UUID.randomUUID());
        List<MedicationDosage> expected = Arrays.asList(first, second);

        when(medicationDosageRepository.findByPatientIdAndMedicationId(patientId, medicationId))
                .thenReturn(expected);
        lenient().when(medicationDosageRepository.findByPatientIdAndMedicationId(medicationId, patientId))
                .thenReturn(Collections.emptyList());

        List<MedicationDosage> result = service.getMedicationDosagesByPatientIdAndMedicationId(patientId, medicationId);

        assertSame(expected, result);
        assertEquals(2, result.size());
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
        verify(medicationDosageRepository).findByPatientIdAndMedicationId(patientId, medicationId);
        verifyNoMoreInteractions(medicationDosageRepository);
    }
}
