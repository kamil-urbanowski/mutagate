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

class CorrelationServiceImplMutaGate36Test {

    @Test
    void eventsFoundAfterDosagesAreCountedInCorrelationAnalysis() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();

        MedicationDosage dosage = new MedicationDosage();
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(LocalDateTime.of(2024, 1, 1, 8, 0));

        MedicalEvent symptom = new MedicalEvent();
        symptom.setCategory(MedicalEventCategory.SYMPTOM);
        symptom.setSeverity(MedicalEventSeverity.MILD);

        MedicalEvent adverse = new MedicalEvent();
        adverse.setCategory(MedicalEventCategory.ADVERSE_REACTION);
        adverse.setSeverity(MedicalEventSeverity.SEVERE);

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return List.of(symptom, adverse);
                    }
                    if (method.getName().equals("toString")) {
                        return "eventRepoStub";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    return null;
                });

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationId")) {
                        return List.of(dosage);
                    }
                    if (method.getName().equals("toString")) {
                        return "dosageRepoStub";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    return null;
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        MedicationCorrelationAnalysis result =
                service.generateMedicationCorrelationAnalysis(patientId, medicationId);

        assertEquals(1L, result.totalDosages());
        assertEquals(2L, result.totalEventsAfterDosage());
        assertEquals(100.0, result.correlationPercentage());
        assertEquals(1.0, result.correlationStrength());
        assertEquals(1L, result.eventsByCategoryCount().get(MedicalEventCategory.SYMPTOM));
        assertEquals(1L, result.eventsByCategoryCount().get(MedicalEventCategory.ADVERSE_REACTION));
        assertEquals(1L, result.eventsBySeverityCount().get(MedicalEventSeverity.MILD));
        assertEquals(1L, result.eventsBySeverityCount().get(MedicalEventSeverity.SEVERE));
    }
}
