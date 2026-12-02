package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageServiceImplMutaGate3Test {

    @Test
    void getMedicationDosagesByPatientIdAndAdministered_returnsRepositoryResult() {
        MedicationDosageRepository repository = Mockito.mock(MedicationDosageRepository.class);
        MedicationDosageServiceImpl service = new MedicationDosageServiceImpl(repository);

        UUID patientId = UUID.randomUUID();
        MedicationDosage first = new MedicationDosage();
        MedicationDosage second = new MedicationDosage();
        List<MedicationDosage> expected = Arrays.asList(first, second);

        Mockito.when(repository.findByPatientIdAndAdministered(patientId, true)).thenReturn(expected);

        List<MedicationDosage> result = service.getMedicationDosagesByPatientIdAndAdministered(patientId, true);

        assertSame(expected, result);
        assertEquals(2, result.size());
        Mockito.verify(repository).findByPatientIdAndAdministered(patientId, true);
    }
}
