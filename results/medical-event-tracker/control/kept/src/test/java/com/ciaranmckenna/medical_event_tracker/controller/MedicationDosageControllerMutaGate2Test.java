package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate2Test {

    private static class StubService implements MedicationDosageService {
        UUID capturedPatientId;
        LocalDateTime capturedCurrent;
        LocalDateTime capturedFuture;
        List<MedicationDosage> toReturn = new ArrayList<>();

        @Override
        public List<MedicationDosage> getUpcomingDosages(UUID patientId, LocalDateTime currentTime,
                                                         LocalDateTime futureTime) {
            capturedPatientId = patientId;
            capturedCurrent = currentTime;
            capturedFuture = futureTime;
            return toReturn;
        }

        @Override
        public MedicationDosage createMedicationDosage(MedicationDosage d) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<MedicationDosage> getMedicationDosageById(UUID id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientId(UUID patientId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MedicationDosage updateMedicationDosage(MedicationDosage d) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteMedicationDosage(UUID id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MedicationDosage markDosageAsAdministered(UUID id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndMedicationId(UUID p, UUID m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndSchedule(UUID p, DosageSchedule s) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndAdministered(UUID p, boolean a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndDateRange(UUID p, LocalDateTime s,
                                                                                  LocalDateTime e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMissedDosages(UUID p, LocalDateTime c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public BigDecimal getAverageDosageAmount(UUID p, UUID m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getRecentDosages(UUID p, int d) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long countDosagesByPatientIdAndSchedule(UUID p, DosageSchedule s) {
            throw new UnsupportedOperationException();
        }
    }

    private static MedicationDosage dosage(UUID patientId, DosageSchedule schedule, String unit,
                                           boolean administered, String notes) {
        MedicationDosage d = new MedicationDosage();
        d.setId(UUID.randomUUID());
        d.setPatientId(patientId);
        d.setMedicationId(UUID.randomUUID());
        d.setAdministrationTime(LocalDateTime.now().plusHours(1));
        d.setDosageAmount(new BigDecimal("2.500"));
        d.setDosageUnit(unit);
        d.setSchedule(schedule);
        d.setAdministered(administered);
        d.setNotes(notes);
        d.setCreatedAt(LocalDateTime.of(2026, 1, 2, 3, 4));
        d.setUpdatedAt(LocalDateTime.of(2026, 5, 6, 7, 8));
        return d;
    }

    @Test
    void upcomingDosagesUsesHoursAheadWindowAndMapsAllFieldsInOrder() {
        StubService service = new StubService();
        UUID patientId = UUID.randomUUID();
        MedicationDosage first = dosage(patientId, DosageSchedule.AM, "mg", false, "first");
        MedicationDosage second = dosage(patientId, DosageSchedule.BEDTIME, "ml", true, null);
        service.toReturn = List.of(first, second);

        MedicationDosageController controller = new MedicationDosageController(service);

        LocalDateTime before = LocalDateTime.now();
        ResponseEntity<List<MedicationDosageResponse>> result = controller.getUpcomingDosages(patientId, 12);
        LocalDateTime after = LocalDateTime.now();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(patientId, service.capturedPatientId);

        assertNotNull(service.capturedCurrent);
        assertFalse(service.capturedCurrent.isBefore(before));
        assertFalse(service.capturedCurrent.isAfter(after));
        assertEquals(Duration.ofHours(12), Duration.between(service.capturedCurrent, service.capturedFuture));

        List<MedicationDosageResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        MedicationDosageResponse r1 = body.get(0);
        assertEquals(first.getId(), r1.id());
        assertEquals(patientId, r1.patientId());
        assertEquals(first.getMedicationId(), r1.medicationId());
        assertEquals(first.getAdministrationTime(), r1.administrationTime());
        assertEquals(new BigDecimal("2.500"), r1.dosageAmount());
        assertEquals("mg", r1.dosageUnit());
        assertEquals(DosageSchedule.AM, r1.schedule());
        assertFalse(r1.administered());
        assertEquals("first", r1.notes());
        assertEquals(LocalDateTime.of(2026, 1, 2, 3, 4), r1.createdAt());
        assertEquals(LocalDateTime.of(2026, 5, 6, 7, 8), r1.updatedAt());

        MedicationDosageResponse r2 = body.get(1);
        assertEquals(second.getId(), r2.id());
        assertEquals(DosageSchedule.BEDTIME, r2.schedule());
        assertEquals("ml", r2.dosageUnit());
        assertTrue(r2.administered());
        assertEquals(null, r2.notes());
    }
}
