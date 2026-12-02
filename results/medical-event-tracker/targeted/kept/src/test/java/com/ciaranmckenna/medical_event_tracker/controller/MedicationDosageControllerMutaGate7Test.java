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
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate7Test {

    private static class StubService implements MedicationDosageService {
        private final MedicationDosage dosage;

        StubService(MedicationDosage dosage) {
            this.dosage = dosage;
        }

        @Override
        public MedicationDosage createMedicationDosage(MedicationDosage medicationDosage) {
            return null;
        }

        @Override
        public Optional<MedicationDosage> getMedicationDosageById(UUID id) {
            return Optional.ofNullable(dosage);
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientId(UUID patientId) {
            return List.of();
        }

        @Override
        public MedicationDosage updateMedicationDosage(MedicationDosage medicationDosage) {
            return null;
        }

        @Override
        public void deleteMedicationDosage(UUID id) {
        }

        @Override
        public MedicationDosage markDosageAsAdministered(UUID id) {
            return null;
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndMedicationId(UUID patientId, UUID medicationId) {
            return List.of();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndSchedule(UUID patientId, DosageSchedule schedule) {
            return List.of();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndAdministered(UUID patientId, boolean administered) {
            return List.of();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientIdAndDateRange(UUID patientId,
                                                                                  LocalDateTime startTime,
                                                                                  LocalDateTime endTime) {
            return List.of();
        }

        @Override
        public List<MedicationDosage> getMissedDosages(UUID patientId, LocalDateTime cutoffTime) {
            return List.of();
        }

        @Override
        public List<MedicationDosage> getUpcomingDosages(UUID patientId, LocalDateTime currentTime, LocalDateTime futureTime) {
            return List.of();
        }

        @Override
        public BigDecimal getAverageDosageAmount(UUID patientId, UUID medicationId) {
            return null;
        }

        @Override
        public List<MedicationDosage> getRecentDosages(UUID patientId, int daysBack) {
            return List.of();
        }

        @Override
        public long countDosagesByPatientIdAndSchedule(UUID patientId, DosageSchedule schedule) {
            return 0;
        }
    }

    @Test
    void getMedicationDosageByIdReturnsOkWithMappedBody() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

        MedicationDosage dosage = new MedicationDosage();
        dosage.setId(id);
        dosage.setPatientId(patientId);
        dosage.setMedicationId(medicationId);
        dosage.setAdministrationTime(time);
        dosage.setDosageAmount(new BigDecimal("2.500"));
        dosage.setDosageUnit("mg");
        dosage.setSchedule(DosageSchedule.AM);
        dosage.setAdministered(true);
        dosage.setNotes("note");

        MedicationDosageController controller =
                new MedicationDosageController(new StubService(dosage));

        ResponseEntity<MedicationDosageResponse> result = controller.getMedicationDosageById(id);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(id, body.id());
        assertEquals(patientId, body.patientId());
        assertEquals(medicationId, body.medicationId());
        assertEquals(time, body.administrationTime());
        assertEquals(new BigDecimal("2.500"), body.dosageAmount());
        assertEquals("mg", body.dosageUnit());
        assertEquals(DosageSchedule.AM, body.schedule());
        assertTrue(body.administered());
        assertEquals("note", body.notes());
    }
}
