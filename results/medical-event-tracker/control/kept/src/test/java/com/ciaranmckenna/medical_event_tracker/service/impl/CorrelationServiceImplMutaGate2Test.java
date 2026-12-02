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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationServiceImplMutaGate2Test {

    private static MedicalEvent event(UUID patientId, LocalDateTime time,
                                      MedicalEventCategory category, MedicalEventSeverity severity) {
        MedicalEvent e = new MedicalEvent();
        e.setPatientId(patientId);
        e.setEventTime(time);
        e.setCategory(category);
        e.setSeverity(severity);
        return e;
    }

    @Test
    void aggregatesEventsInEachDosageWindowIntoCorrelationAnalysis() {
        UUID patientId = UUID.fromString("11111111-2222-3333-4444-555555555555");
        UUID medicationId = UUID.fromString("abcdef12-3456-7890-abcd-ef1234567890");

        LocalDateTime t1 = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 1, 3, 8, 0);

        MedicationDosage d1 = new MedicationDosage();
        d1.setAdministrationTime(t1);
        MedicationDosage d2 = new MedicationDosage();
        d2.setAdministrationTime(t2);
        List<MedicationDosage> dosages = List.of(d1, d2);

        List<LocalDateTime[]> windows = new ArrayList<>();
        List<Object[]> dosageQueryArgs = new ArrayList<>();

        MedicationDosageRepository dosageRepo = (MedicationDosageRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicationDosageRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndMedicationId")) {
                        dosageQueryArgs.add(args);
                        return dosages;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        MedicalEventRepository eventRepo = (MedicalEventRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{MedicalEventRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByPatientIdAndEventTimeBetween")) {
                        assertEquals(patientId, args[0]);
                        LocalDateTime start = (LocalDateTime) args[1];
                        LocalDateTime end = (LocalDateTime) args[2];
                        windows.add(new LocalDateTime[]{start, end});
                        if (start.equals(t1)) {
                            return List.of(
                                    event(patientId, t1.plusHours(1), MedicalEventCategory.SYMPTOM, MedicalEventSeverity.MILD),
                                    event(patientId, t1.plusHours(2), MedicalEventCategory.ADVERSE_REACTION, MedicalEventSeverity.SEVERE));
                        }
                        return List.of(
                                event(patientId, t2.plusHours(3), MedicalEventCategory.SYMPTOM, MedicalEventSeverity.MILD));
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CorrelationServiceImpl service = new CorrelationServiceImpl(eventRepo, dosageRepo);

        LocalDateTime before = LocalDateTime.now();
        MedicationCorrelationAnalysis result = service.generateMedicationCorrelationAnalysis(patientId, medicationId);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(1, dosageQueryArgs.size());
        assertEquals(patientId, dosageQueryArgs.get(0)[0]);
        assertEquals(medicationId, dosageQueryArgs.get(0)[1]);

        assertEquals(2, windows.size());
        assertEquals(t1, windows.get(0)[0]);
        assertEquals(t1.plusHours(24), windows.get(0)[1]);
        assertEquals(t2, windows.get(1)[0]);
        assertEquals(t2.plusHours(24), windows.get(1)[1]);

        assertEquals(medicationId, result.medicationId());
        assertEquals(patientId, result.patientId());
        assertEquals("Medication abcdef12", result.medicationName());
        assertEquals(2L, result.totalDosages());
        assertEquals(3L, result.totalEventsAfterDosage());
        assertEquals(100.0, result.correlationPercentage());
        assertEquals(1.0, result.correlationStrength());

        assertEquals(2, result.eventsByCategoryCount().size());
        assertEquals(2L, result.eventsByCategoryCount().get(MedicalEventCategory.SYMPTOM));
        assertEquals(1L, result.eventsByCategoryCount().get(MedicalEventCategory.ADVERSE_REACTION));

        assertEquals(2, result.eventsBySeverityCount().size());
        assertEquals(2L, result.eventsBySeverityCount().get(MedicalEventSeverity.MILD));
        assertEquals(1L, result.eventsBySeverityCount().get(MedicalEventSeverity.SEVERE));

        assertNotNull(result.analysisGeneratedAt());
        assertTrue(!result.analysisGeneratedAt().isBefore(before) && !result.analysisGeneratedAt().isAfter(after));
    }
}
