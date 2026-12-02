package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationDosageRequest;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import com.ciaranmckenna.medical_event_tracker.exception.MedicationDosageNotFoundException;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageControllerMutaGate1Test {

    private static class StubService implements MedicationDosageService {
        MedicationDosage captured;
        MedicationDosage toReturn;
        RuntimeException toThrow;

        @Override
        public MedicationDosage updateMedicationDosage(MedicationDosage medicationDosage) {
            captured = medicationDosage;
            if (toThrow != null) {
                throw toThrow;
            }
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
        public List<MedicationDosage> getMedicationDosagesByPatientId(UUID patientId) {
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
    void updateMapsRequestToEntityAndServiceResultToResponseAndHandlesNotFound() {
        StubService service = new StubService();
        MedicationDosageController controller = new MedicationDosageController(service);

        UUID dosageId = UUID.randomUUID();
        UUID pathId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime adminTime = LocalDateTime.of(2024, 3, 4, 5, 6, 7);
        BigDecimal amount = new BigDecimal("12.345");

        UpdateMedicationDosageRequest request = new UpdateMedicationDosageRequest(
                dosageId, patientId, medicationId, adminTime, amount,
                "mg", DosageSchedule.BEDTIME, true, "some notes");

        MedicationDosage returned = new MedicationDosage();
        UUID returnedId = UUID.randomUUID();
        UUID returnedPatient = UUID.randomUUID();
        UUID returnedMedication = UUID.randomUUID();
        LocalDateTime returnedAdmin = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        LocalDateTime created = LocalDateTime.of(2022, 5, 6, 7, 8, 9);
        LocalDateTime updated = LocalDateTime.of(2022, 6, 7, 8, 9, 10);
        returned.setId(returnedId);
        returned.setPatientId(returnedPatient);
        returned.setMedicationId(returnedMedication);
        returned.setAdministrationTime(returnedAdmin);
        returned.setDosageAmount(new BigDecimal("7.5"));
        returned.setDosageUnit("ml");
        returned.setSchedule(DosageSchedule.AM);
        returned.setAdministered(false);
        returned.setNotes("returned notes");
        returned.setCreatedAt(created);
        returned.setUpdatedAt(updated);
        service.toReturn = returned;

        ResponseEntity<MedicationDosageResponse> result = controller.updateMedicationDosage(pathId, request);

        // Entity passed to the service is mapped from the request body (id from the body, not the path)
        MedicationDosage passed = service.captured;
        assertNotNull(passed);
        assertEquals(dosageId, passed.getId());
        assertEquals(patientId, passed.getPatientId());
        assertEquals(medicationId, passed.getMedicationId());
        assertEquals(adminTime, passed.getAdministrationTime());
        assertEquals(amount, passed.getDosageAmount());
        assertEquals("mg", passed.getDosageUnit());
        assertEquals(DosageSchedule.BEDTIME, passed.getSchedule());
        assertTrue(passed.isAdministered());
        assertEquals("some notes", passed.getNotes());

        // Response is mapped from the service's returned entity
        assertEquals(HttpStatus.OK, result.getStatusCode());
        MedicationDosageResponse body = result.getBody();
        assertNotNull(body);
        assertEquals(returnedId, body.id());
        assertEquals(returnedPatient, body.patientId());
        assertEquals(returnedMedication, body.medicationId());
        assertEquals(returnedAdmin, body.administrationTime());
        assertEquals(new BigDecimal("7.5"), body.dosageAmount());
        assertEquals("ml", body.dosageUnit());
        assertEquals(DosageSchedule.AM, body.schedule());
        assertFalse(body.administered());
        assertEquals("returned notes", body.notes());
        assertEquals(created, body.createdAt());
        assertEquals(updated, body.updatedAt());

        // Not found from the service yields a 404 with no body
        service.toThrow = new MedicationDosageNotFoundException(dosageId);
        ResponseEntity<MedicationDosageResponse> notFound = controller.updateMedicationDosage(pathId, request);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNull(notFound.getBody());
    }
}
