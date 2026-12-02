package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationImpactAnalysis;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import com.ciaranmckenna.medical_event_tracker.repository.MedicationDosageRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationServiceImplMutaGate25Test {

    @Test
    void effectivenessScoreIsNormalisedByDividingEventsPerDosageByTen() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 11, 0, 0);

        List<MedicationDosage> dosages = new ArrayList<>();
        MedicationDosage dosage = new MedicationDosage();
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(start.plusDays(1));
        dosages.add(dosage);

        List<MedicalEvent> events = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            MedicalEvent event = new MedicalEvent();
            event.setPatientId(patientId);
            event.setEventTime(start.plusDays(2));
            event.setCategory(MedicalEventCategory.OBSERVATION);
            event.setSeverity(MedicalEventSeverity.MILD);
            events.add(event);
        }

        MedicationDosageRepository dosageRepository = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return dosages;
                    }
                    return null;
                });

        MedicalEventRepository eventRepository = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    return null;
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepository, dosageRepository);

        MedicationImpactAnalysis analysis =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        // 5 events / 1 dosage = 5.0 per dosage; 1.0 - 5.0 / 10.0 = 0.5
        // (with multiplication it would be 1.0 - 50.0, clamped to 0.0)
        assertEquals(0.5, analysis.effectivenessScore(), 1e-9);
    }
}
