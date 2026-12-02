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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageControllerMutaGate35Test {

    private static class StubService implements MedicationDosageService {
        UUID receivedId;
        MedicationDosage toReturn;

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
            receivedId = id;
            return toReturn;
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

    @Test
    void markDosageAsAdministeredReturnsOkWithMappedBody() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        MedicationDosage dosage = new MedicationDosage(patientId, medicationId, time,
                new BigDecimal("2.5"), "mg", DosageSchedule.AM, true, "done");
        dosage.setId(id);

        StubService service = new StubService();
        service.toReturn = dosage;
        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<MedicationDosageResponse> result = controller.markDosageAsAdministered(id);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(id, service.receivedId);
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(id, body.id());
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals(time, body.administrationTime());
        assertEquals(new BigDecimal("2.5"), body.dosageAmount());
        assertEquals("mg", body.dosageUnit());
        assertEquals(DosageSchedule.AM, body.schedule());
        assertEquals(true, body.administered());
        assertEquals("done", body.notes());
    }
}
