package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.service.MedicationDosageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate5Test {

    private static class StubService implements MedicationDosageService {
        UUID capturedPatientId;
        DosageSchedule capturedSchedule;
        int calls;
        List<MedicationDosage> result = new ArrayList<>();

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndSchedule(UUID patientId, DosageSchedule schedule) {
            calls++;
            capturedPatientId = patientId;
            capturedSchedule = schedule;
            return result;
        }

        @Override
        public MedicationDosage createMedicationDosage(MedicationDosage medicationDosage) {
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
        public MedicationDosage updateMedicationDosage(MedicationDosage medicationDosage) {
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
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndMedicationId(UUID patientId, UUID medicationId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndAdministered(UUID patientId, boolean administered) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndDateRange(UUID patientId,
                                                                                  LocalDateTime startTime,
                                                                                  LocalDateTime endTime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getMissedDosages(UUID patientId, LocalDateTime cutoffTime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getUpcomingDosages(UUID patientId, LocalDateTime currentTime, LocalDateTime futureTime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public BigDecimal getAverageDosageAmount(UUID patientId, UUID medicationId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationDosage> getRecentDosages(UUID patientId, int daysBack) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long countDosagesByPatientIdAndSchedule(UUID patientId, DosageSchedule schedule) {
            throw new UnsupportedOperationException();
        }
    }

    private MedicationDosage build(UUID id, UUID patientId, UUID medicationId, LocalDateTime adminTime,
                                   BigDecimal amount, String unit, DosageSchedule schedule,
                                   boolean administered, String notes,
                                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        MedicationDosage d = new MedicationDosage();
        d.setId(id);
        d.setPatientId(patientId);
        d.setMedicationId(medicationId);
        d.setAdministrationTime(adminTime);
        d.setDosageAmount(amount);
        d.setDosageUnit(unit);
        d.setSchedule(schedule);
        d.setAdministered(administered);
        d.setNotes(notes);
        d.setCreatedAt(createdAt);
        d.setUpdatedAt(updatedAt);
        return d;
    }

    @Test
    void getMedicationDosagesBySchedule_passesArgumentsAndMapsAllFieldsInOrder() {
        StubService service = new StubService();
        MedicationDosageController controller = new MedicationDosageController(service);

        UUID patientId = UUID.randomUUID();
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID med1 = UUID.randomUUID();
        UUID med2 = UUID.randomUUID();
        LocalDateTime t1 = LocalDateTime.of(2024, 1, 2, 8, 30);
        LocalDateTime t2 = LocalDateTime.of(2024, 1, 3, 9, 45);
        LocalDateTime c1 = LocalDateTime.of(2024, 1, 1, 1, 1);
        LocalDateTime u1 = LocalDateTime.of(2024, 1, 1, 2, 2);
        LocalDateTime c2 = LocalDateTime.of(2024, 1, 1, 3, 3);
        LocalDateTime u2 = LocalDateTime.of(2024, 1, 1, 4, 4);

        service.result.add(build(id1, patientId, med1, t1, new BigDecimal("2.500"), "mg",
                DosageSchedule.BEDTIME, true, "first note", c1, u1));
        service.result.add(build(id2, patientId, med2, t2, new BigDecimal("10"), "ml",
                DosageSchedule.BEDTIME, false, null, c2, u2));

        ResponseEntity<List<MedicationDosageResponse>> response =
                controller.getMedicationDosagesBySchedule(patientId, DosageSchedule.BEDTIME);

        assertEquals(1, service.calls);
        assertSame(patientId, service.capturedPatientId);
        assertEquals(DosageSchedule.BEDTIME, service.capturedSchedule);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<MedicationDosageResponse> body = response.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        MedicationDosageResponse r1 = body.get(0);
        assertEquals(id1, r1.id());
        assertEquals(patientId, r1.patientId());
        assertEquals(med1, r1.medicationId());
        assertEquals(t1, r1.administrationTime());
        assertEquals(new BigDecimal("2.500"), r1.dosageAmount());
        assertEquals("mg", r1.dosageUnit());
        assertEquals(DosageSchedule.BEDTIME, r1.schedule());
        assertTrue(r1.administered());
        assertEquals("first note", r1.notes());
        assertEquals(c1, r1.createdAt());
        assertEquals(u1, r1.updatedAt());

        MedicationDosageResponse r2 = body.get(1);
        assertEquals(id2, r2.id());
        assertEquals(patientId, r2.patientId());
        assertEquals(med2, r2.medicationId());
        assertEquals(t2, r2.administrationTime());
        assertEquals(new BigDecimal("10"), r2.dosageAmount());
        assertEquals("ml", r2.dosageUnit());
        assertEquals(DosageSchedule.BEDTIME, r2.schedule());
        assertEquals(false, r2.administered());
        assertEquals(null, r2.notes());
        assertEquals(c2, r2.createdAt());
        assertEquals(u2, r2.updatedAt());
    }
}
