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

class CorrelationServiceImplMutaGate2Test {

    @Test
    void averageEventsPerDayDividesEventCountByNumberOfDays() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 3, 0, 0);

        List<MedicalEvent> events = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            MedicalEvent event = new MedicalEvent();
            event.setPatientId(patientId);
            event.setEventTime(start.plusHours(i));
            event.setCategory(MedicalEventCategory.SYMPTOM);
            event.setSeverity(MedicalEventSeverity.MILD);
            events.add(event);
        }

        MedicalEventRepository eventRepository = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        return events;
                    }
                    return null;
                });

        MedicationDosageRepository dosageRepository = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationIdAndAdministrationTimeBetween")) {
                        return new ArrayList<MedicationDosage>();
                    }
                    return null;
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepository, dosageRepository);

        MedicationImpactAnalysis analysis =
                service.generateMedicationImpactAnalysis(patientId, medicationId, start, end);

        // 4 events over 2 days = 2.0 per day (multiplication would give 8.0)
        assertEquals(2.0, analysis.eventRatePercentage(), 1e-9);
    }
}
