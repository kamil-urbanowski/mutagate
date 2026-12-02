package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.UpdateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import com.ciaranmckenna.medical_event_tracker.service.MedicationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationControllerMutaGate7Test {

    private static class StubMedicationService implements MedicationService {
        final List<UUID> requestedIds = new ArrayList<>();
        MedicationResponse toReturn;

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            throw new UnsupportedOperationException();
        }

        @Override
        public MedicationResponse getMedicationById(UUID id) {
            requestedIds.add(id);
            return toReturn;
        }

        @Override
        public MedicationResponse updateMedication(UUID id, UpdateMedicationRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteMedication(UUID id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> searchMedications(String searchTerm) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getMedicationsByType(Medication.MedicationType type) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getMostCommonlyUsedMedications() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean medicationExistsByName(String name) {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    void getMedicationByIdReturnsOkWithServiceResultForRequestedId() {
        UUID id = UUID.randomUUID();
        MedicationResponse expected = new MedicationResponse(
                id,
                "Ibuprofen",
                "Ibuprofen generic",
                Medication.MedicationType.TABLET,
                new BigDecimal("200.000"),
                "mg",
                "ACME",
                "Pain relief",
                true,
                LocalDateTime.of(2024, 1, 1, 10, 0),
                LocalDateTime.of(2024, 1, 2, 11, 0));

        StubMedicationService service = new StubMedicationService();
        service.toReturn = expected;
        MedicationController controller = new MedicationController(service);

        ResponseEntity<MedicationResponse> response = controller.getMedicationById(id);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        assertEquals(1, service.requestedIds.size());
        assertEquals(id, service.requestedIds.get(0));
    }
}
