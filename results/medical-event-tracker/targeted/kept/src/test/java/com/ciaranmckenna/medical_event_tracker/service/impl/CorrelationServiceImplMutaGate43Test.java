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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate43Test {

    private static MedicalEvent event(MedicalEventSeverity severity, MedicalEventCategory category) {
        MedicalEvent e = new MedicalEvent();
        e.setSeverity(severity);
        e.setCategory(category);
        return e;
    }

    @Test
    void correlationAnalysisCountsEventsBySeverity() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        MedicationDosage dosage = new MedicationDosage();
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(LocalDateTime.of(2024, 1, 1, 8, 0));

        List<MedicalEvent> events = List.of(
                event(MedicalEventSeverity.MILD, MedicalEventCategory.SYMPTOM),
                event(MedicalEventSeverity.MILD, MedicalEventCategory.OBSERVATION),
                event(MedicalEventSeverity.SEVERE, MedicalEventCategory.ADVERSE_REACTION));

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationId")) {
                        return List.of(dosage);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationCorrelationAnalysis result =
                service.generateMedicationCorrelationAnalysis(patientId, medicationId);

        Map<MedicalEventSeverity, Long> expected = new EnumMap<>(MedicalEventSeverity.class);
        expected.put(MedicalEventSeverity.MILD, 2L);
        expected.put(MedicalEventSeverity.SEVERE, 1L);

        assertEquals(expected, result.eventsBySeverityCount());
    }
}
