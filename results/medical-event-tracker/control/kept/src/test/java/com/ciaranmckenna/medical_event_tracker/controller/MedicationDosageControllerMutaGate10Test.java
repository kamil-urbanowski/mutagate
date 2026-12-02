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

class MedicationDosageControllerMutaGate10Test {

    private static class StubService implements MedicationDosageService {
        UUID receivedPatientId;
        int calls = 0;
        List<MedicationDosage> toReturn = new ArrayList<>();

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientId(UUID patientId) {
            calls++;
            receivedPatientId = patientId;
            return toReturn;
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
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndSchedule(UUID patientId, DosageSchedule schedule) {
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

    private MedicationDosage dosage(UUID id, UUID patientId, UUID medicationId, LocalDateTime time,
                                    String amount, String unit, DosageSchedule schedule,
                                    boolean administered, String notes,
                                    LocalDateTime created, LocalDateTime updated) {
        MedicationDosage d = new MedicationDosage();
        d.setId(id);
        d.setPatientId(patientId);
        d.setMedicationId(medicationId);
        d.setAdministrationTime(time);
        d.setDosageAmount(new BigDecimal(amount));
        d.setDosageUnit(unit);
        d.setSchedule(schedule);
        d.setAdministered(administered);
        d.setNotes(notes);
        d.setCreatedAt(created);
        d.setUpdatedAt(updated);
        return d;
    }

    @Test
    void returnsOkWithAllDosagesMappedInOrderAndPassesPatientIdToService() {
        UUID patientId = UUID.randomUUID();
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID med1 = UUID.randomUUID();
        UUID med2 = UUID.randomUUID();
        LocalDateTime t1 = LocalDateTime.of(2024, 3, 1, 8, 30);
        LocalDateTime t2 = LocalDateTime.of(2024, 3, 1, 20, 15);
        LocalDateTime c1 = LocalDateTime.of(2024, 2, 28, 10, 0);
        LocalDateTime u1 = LocalDateTime.of(2024, 2, 29, 11, 0);
        LocalDateTime c2 = LocalDateTime.of(2024, 2, 27, 9, 0);
        LocalDateTime u2 = LocalDateTime.of(2024, 2, 28, 12, 0);

        StubService service = new StubService();
        service.toReturn = List.of(
                dosage(id1, patientId, med1, t1, "2.5", "mg", DosageSchedule.AM, true, "first", c1, u1),
                dosage(id2, patientId, med2, t2, "10.125", "ml", DosageSchedule.BEDTIME, false, null, c2, u2));

        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<List<MedicationDosageResponse>> result =
                controller.getMedicationDosagesByPatientId(patientId);

        assertEquals(1, service.calls);
        assertEquals(patientId, service.receivedPatientId);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        List<MedicationDosageResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        MedicationDosageResponse r1 = body.get(0);
        assertEquals(id1, r1.id());
        assertEquals(patientId, r1.patientId());
        assertEquals(med1, r1.medicationId());
        assertEquals(t1, r1.administrationTime());
        assertEquals(new BigDecimal("2.5"), r1.dosageAmount());
        assertEquals("mg", r1.dosageUnit());
        assertEquals(DosageSchedule.AM, r1.schedule());
        assertEquals(true, r1.administered());
        assertEquals("first", r1.notes());
        assertEquals(c1, r1.createdAt());
        assertEquals(u1, r1.updatedAt());

        MedicationDosageResponse r2 = body.get(1);
        assertEquals(id2, r2.id());
        assertEquals(patientId, r2.patientId());
        assertEquals(med2, r2.medicationId());
        assertEquals(t2, r2.administrationTime());
        assertEquals(new BigDecimal("10.125"), r2.dosageAmount());
        assertEquals("ml", r2.dosageUnit());
        assertEquals(DosageSchedule.BEDTIME, r2.schedule());
        assertEquals(false, r2.administered());
        assertEquals(null, r2.notes());
        assertEquals(c2, r2.createdAt());
        assertEquals(u2, r2.updatedAt());
    }
}
