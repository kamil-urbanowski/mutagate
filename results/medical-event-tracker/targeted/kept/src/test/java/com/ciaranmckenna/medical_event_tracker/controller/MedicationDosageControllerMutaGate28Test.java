package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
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

class MedicationDosageControllerMutaGate28Test {

    private static class CapturingService implements MedicationDosageService {
        MedicationDosage captured;

        @Override
        public MedicationDosage createMedicationDosage(MedicationDosage medicationDosage) {
            return medicationDosage;
        }

        @Override
        public Optional<MedicationDosage> getMedicationDosageById(UUID id) {
            return Optional.empty();
        }

        @Override
        public List<MedicationDosage> getMedicationDosagesByPatientId(UUID patientId) {
            return List.of();
        }

        @Override
        public MedicationDosage updateMedicationDosage(MedicationDosage medicationDosage) {
            this.captured = medicationDosage;
            return medicationDosage;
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
    void updateMedicationDosagePassesDosageAmountToServiceAndResponse() {
        CapturingService service = new CapturingService();
        MedicationDosageController controller = new MedicationDosageController(service);

        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2024, 1, 15, 8, 30);
        BigDecimal amount = new BigDecimal("12.5");

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                id, patientId, medicationId, time, amount, "mg", DosageSchedule.AM, true, "note");

        ResponseEntity<MedicationDosageResponse> result = controller.updateMedicationDosage(id, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(service.captured);
        assertEquals(amount, service.captured.getDosageAmount());
        assertNotNull(result.getBody());
        assertEquals(amount, result.getBody().dosageAmount());
    }
}
