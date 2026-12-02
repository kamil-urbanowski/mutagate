package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationDosageRequest;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate8Test {

    private static class StubService implements MedicationDosageService {
        MedicationDosage received;
        int createCalls;
        final MedicationDosage toReturn;

        StubService(MedicationDosage toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public MedicationDosage createMedicationDosage(MedicationDosage medicationDosage) {
            createCalls++;
            received = medicationDosage;
            return toReturn;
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
    void createMedicationDosageMapsRequestToServiceAndServiceResultToCreatedResponse() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime requestTime = LocalDateTime.of(2024, 3, 5, 8, 30);
        BigDecimal requestAmount = new BigDecimal("2.500");

        CreateMedicationDosageRequest request = new CreateMedicationDosageRequest(
                patientId, medicationId, requestTime, requestAmount,
                "mg", DosageSchedule.BEDTIME, true, "request notes");

        UUID savedId = UUID.randomUUID();
        UUID savedPatientId = UUID.randomUUID();
        UUID savedMedicationId = UUID.randomUUID();
        LocalDateTime savedTime = LocalDateTime.of(2024, 3, 5, 9, 45);
        LocalDateTime createdAt = LocalDateTime.of(2024, 3, 6, 10, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 3, 7, 11, 0);

        MedicationDosage saved = new MedicationDosage();
        saved.setId(savedId);
        saved.setPatientId(savedPatientId);
        saved.setMedicationId(savedMedicationId);
        saved.setAdministrationTime(savedTime);
        saved.setDosageAmount(new BigDecimal("7.125"));
        saved.setDosageUnit("ml");
        saved.setSchedule(DosageSchedule.MIDDAY);
        saved.setAdministered(true);
        saved.setNotes("saved notes");
        saved.setCreatedAt(createdAt);
        saved.setUpdatedAt(updatedAt);

        StubService service = new StubService(saved);
        MedicationDosageController controller = new MedicationDosageController(service);

        ResponseEntity<MedicationDosageResponse> result = controller.createMedicationDosage(request);

        // Request mapped onto the entity handed to the service
        assertEquals(1, service.createCalls);
        MedicationDosage received = service.received;
        assertNotNull(received);
        assertEquals(patientId, received.getPatientId());
        assertEquals(medicationId, received.getMedicationId());
        assertEquals(requestTime, received.getAdministrationTime());
        assertEquals(requestAmount, received.getDosageAmount());
        assertEquals("mg", received.getDosageUnit());
        assertEquals(DosageSchedule.BEDTIME, received.getSchedule());
        assertTrue(received.isAdministered());
        assertEquals("request notes", received.getNotes());

        // Response built from what the service returned
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(savedId, body.id());
        assertEquals(savedPatientId, body.patientId());
        assertEquals(savedMedicationId, body.medicationId());
        assertEquals(savedTime, body.administrationTime());
        assertEquals(new BigDecimal("7.125"), body.dosageAmount());
        assertEquals("ml", body.dosageUnit());
        assertEquals(DosageSchedule.MIDDAY, body.schedule());
        assertTrue(body.administered());
        assertEquals("saved notes", body.notes());
        assertSame(createdAt, body.createdAt());
        assertSame(updatedAt, body.updatedAt());
    }
}
