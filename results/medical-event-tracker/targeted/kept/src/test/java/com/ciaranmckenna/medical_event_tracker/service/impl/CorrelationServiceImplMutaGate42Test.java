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
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate42Test {

    private static MedicalEvent event(UUID patientId, MedicalEventCategory category, MedicalEventSeverity severity) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setCategory(category);
        e.setSeverity(severity);
        e.setEventTime(LocalDateTime.of(2024, 1, 1, 12, 0));
        return e;
    }

    @Test
    void correlationAnalysisGroupsEventsByCategory() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        MedicationDosage dosage = new MedicationDosage();
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(LocalDateTime.of(2024, 1, 1, 10, 0));

        List<MedicalEvent> events = List.of(
                event(patientId, MedicalEventCategory.SYMPTOM, MedicalEventSeverity.MILD),
                event(patientId, MedicalEventCategory.SYMPTOM, MedicalEventSeverity.SEVERE),
                event(patientId, MedicalEventCategory.ADVERSE_REACTION, MedicalEventSeverity.MILD));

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

        Map<MedicalEventCategory, Long> byCategory = result.eventsByCategoryCount();
        assertEquals(2, byCategory.size());
        assertEquals(2L, byCategory.get(MedicalEventCategory.SYMPTOM));
        assertEquals(1L, byCategory.get(MedicalEventCategory.ADVERSE_REACTION));
    }
}
