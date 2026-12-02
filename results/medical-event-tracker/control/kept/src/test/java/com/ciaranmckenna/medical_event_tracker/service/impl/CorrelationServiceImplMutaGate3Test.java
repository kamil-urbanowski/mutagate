package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationCorrelationAnalysis;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationServiceImplMutaGate3Test {

    private static final UUID PATIENT_ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID MED_A = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    private static final UUID MED_B = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002");

    @Test
    void generateAllMedicationCorrelationsBuildsOneAnalysisPerDistinctMedicationInOrder() {
        LocalDateTime doseTime = LocalDateTime.of(2024, 1, 1, 8, 0);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setAdministrationTime(doseTime);

        MedicalEvent symptom = new MedicalEvent();
        symptom.setCategory(MedicalEventCategory.SYMPTOM);
        symptom.setSeverity(MedicalEventSeverity.MILD);

        MedicalEvent adverse = new MedicalEvent();
        adverse.setCategory(MedicalEventCategory.ADVERSE_REACTION);
        adverse.setSeverity(MedicalEventSeverity.SEVERE);

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findDistinctMedicationIdsByPatientId":
                            assertEquals(PATIENT_ID, args[0]);
                            return List.of(MED_A, MED_B);
                        case "findByPatientIdAndMedicationId":
                            if (MED_A.equals(args[1])) {
                                return List.of(dosage);
                            }
                            return List.of();
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        assertEquals(PATIENT_ID, args[0]);
                        assertEquals(doseTime, args[1]);
                        assertEquals(doseTime.plusHours(24), args[2]);
                        return List.of(symptom, adverse);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        List<MedicationCorrelationAnalysis> results = service.generateAllMedicationCorrelations(PATIENT_ID);

        assertEquals(2, results.size());

        MedicationCorrelationAnalysis first = results.get(0);
        assertEquals(MED_A, first.medicationId());
        assertEquals(PATIENT_ID, first.patientId());
        assertEquals("Medication aaaaaaaa", first.medicationName());
        assertEquals(1L, first.totalDosages());
        assertEquals(2L, first.totalEventsAfterDosage());
        assertEquals(100.0, first.correlationPercentage());
        assertEquals(1.0, first.correlationStrength());
        assertEquals(1L, first.eventsByCategoryCount().get(MedicalEventCategory.SYMPTOM));
        assertEquals(1L, first.eventsByCategoryCount().get(MedicalEventCategory.ADVERSE_REACTION));
        assertEquals(1L, first.eventsBySeverityCount().get(MedicalEventSeverity.MILD));
        assertEquals(1L, first.eventsBySeverityCount().get(MedicalEventSeverity.SEVERE));

        MedicationCorrelationAnalysis second = results.get(1);
        assertEquals(MED_B, second.medicationId());
        assertEquals(PATIENT_ID, second.patientId());
        assertEquals("Unknown Medication", second.medicationName());
        assertEquals(0L, second.totalDosages());
        assertEquals(0L, second.totalEventsAfterDosage());
        assertEquals(0.0, second.correlationPercentage());
        assertEquals(0.0, second.correlationStrength());
        assertTrue(second.eventsByCategoryCount().isEmpty());
        assertTrue(second.eventsBySeverityCount().isEmpty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.generateAllMedicationCorrelations(null));
        assertEquals("Patient ID cannot be null", ex.getMessage());
    }
}
