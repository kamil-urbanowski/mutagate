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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationControllerMutaGate10Test {

    private static class StubMedicationService implements MedicationService {
        UUID receivedId;
        UpdateMedicationRequest receivedRequest;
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
            this.receivedId = id;
            this.receivedRequest = request;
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
    void updateMedicationReturnsOkResponseWithServiceResultAsBody() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        MedicationResponse expected = new MedicationResponse(
                id, "Updated", "Generic", Medication.MedicationType.TABLET,
                new BigDecimal("5.5"), "mg", "Maker", "Desc", true, now, now);

        StubMedicationService service = new StubMedicationService();
        service.toReturn = expected;
        MedicationController controller = new MedicationController(service);

        UpdateMedicationRequest request = new UpdateMedicationRequest(
                "Updated", "Generic", Medication.MedicationType.TABLET,
                new BigDecimal("5.5"), "mg", "Maker", "Desc");

        ResponseEntity<MedicationResponse> result = controller.updateMedication(id, request);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(expected, result.getBody());
        assertEquals(id, service.receivedId);
        assertSame(request, service.receivedRequest);
    }
}
