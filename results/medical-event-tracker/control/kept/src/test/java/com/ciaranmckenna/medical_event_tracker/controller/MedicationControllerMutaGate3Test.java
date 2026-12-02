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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationControllerMutaGate3Test {

    private static class StubService implements MedicationService {
        UUID receivedId;
        UpdateMedicationRequest receivedRequest;
        int updateCalls;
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
            throw new UnsupportedOperationException();
        }

        @Override
        public MedicationResponse updateMedication(UUID id, UpdateMedicationRequest request) {
            updateCalls++;
            receivedId = id;
            receivedRequest = request;
            return toReturn;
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
    void updateMedicationDelegatesToServiceAndReturnsOkWithServiceResponse() {
        StubService service = new StubService();
        UUID id = UUID.randomUUID();
        UpdateMedicationRequest request = new UpdateMedicationRequest(
                "Ibuprofen", "Ibuprofen generic", Medication.MedicationType.TABLET,
                new BigDecimal("200.000"), "mg", "Acme", "Pain relief");
        MedicationResponse expected = new MedicationResponse(
                id, "Ibuprofen", "Ibuprofen generic", Medication.MedicationType.TABLET,
                new BigDecimal("200.000"), "mg", "Acme", "Pain relief", true,
                LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 2, 10, 0));
        service.toReturn = expected;

        MedicationController controller = new MedicationController(service);

        ResponseEntity<MedicationResponse> result = controller.updateMedication(id, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(expected, result.getBody());
        assertEquals(1, service.updateCalls);
        assertSame(id, service.receivedId);
        assertSame(request, service.receivedRequest);
    }
}
