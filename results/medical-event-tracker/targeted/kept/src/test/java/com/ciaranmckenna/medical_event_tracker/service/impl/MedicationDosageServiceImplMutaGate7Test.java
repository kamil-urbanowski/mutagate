package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageServiceImplMutaGate7Test {

    @Test
    void getRecentDosages_returnsRepositoryResultUsingCutoffBasedOnDaysBack() {
        MedicationDosageRepository repository = Mockito.mock(MedicationDosageRepository.class);
        MedicationDosageServiceImpl service = new MedicationDosageServiceImpl(repository);

        UUID patientId = UUID.randomUUID();
        List<MedicationDosage> expected = new ArrayList<>();
        expected.add(new MedicationDosage());
        Mockito.when(repository.findRecentDosagesByPatientId(Mockito.eq(patientId), Mockito.any(LocalDateTime.class)))
                .thenReturn(expected);

        LocalDateTime before = LocalDateTime.now().minusDays(7);
        List<MedicationDosage> result = service.getRecentDosages(patientId, 7);
        LocalDateTime after = LocalDateTime.now().minusDays(7);

        assertSame(expected, result);
        assertEquals(1, result.size());

        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        Mockito.verify(repository).findRecentDosagesByPatientId(Mockito.eq(patientId), captor.capture());
        LocalDateTime cutoff = captor.getValue();
        assertTrue(!cutoff.isBefore(before) && !cutoff.isAfter(after));
    }
}
