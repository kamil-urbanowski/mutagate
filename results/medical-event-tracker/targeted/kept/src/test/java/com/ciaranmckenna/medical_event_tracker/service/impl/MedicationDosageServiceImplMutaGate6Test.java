package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationDosageServiceImplMutaGate6Test {

    @Mock
    private MedicationDosageRepository medicationDosageRepository;

    @Test
    void getMedicationDosagesByPatientIdAndSchedule_returnsRepositoryResult() {
        MedicationDosageServiceImpl service = new MedicationDosageServiceImpl(medicationDosageRepository);
        UUID patientId = UUID.randomUUID();
        MedicationDosage dosage = new MedicationDosage();
        dosage.setPatientId(patientId);
        dosage.setSchedule(DosageSchedule.PM);
        List<MedicationDosage> expected = List.of(dosage);

        when(medicationDosageRepository.findByPatientIdAndSchedule(patientId, DosageSchedule.PM))
                .thenReturn(expected);

        List<MedicationDosage> result =
                service.getMedicationDosagesByPatientIdAndSchedule(patientId, DosageSchedule.PM);

        assertSame(expected, result);
        assertEquals(1, result.size());
        verify(medicationDosageRepository).findByPatientIdAndSchedule(patientId, DosageSchedule.PM);
    }
}
