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

class MedicationControllerMutaGate6Test {

    private static class StubMedicationService implements MedicationService {
        final List<Medication.MedicationType> requestedTypes = new ArrayList<>();
        List<MedicationResponse> toReturn = new ArrayList<>();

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
            requestedTypes.add(type);
            return toReturn;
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
    void getMedicationsByTypeDelegatesToServiceAndReturnsOkWithSameList() {
        StubMedicationService service = new StubMedicationService();
        MedicationResponse capsule = new MedicationResponse(
                UUID.randomUUID(), "Amoxil", "Amoxicillin",
                Medication.MedicationType.CAPSULE, new BigDecimal("250.000"),
                "mg", "Acme", "Antibiotic", true,
                LocalDateTime.now(), LocalDateTime.now());
        service.toReturn = List.of(capsule);

        MedicationController controller = new MedicationController(service);

        ResponseEntity<List<MedicationResponse>> response =
                controller.getMedicationsByType(Medication.MedicationType.CAPSULE);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(service.toReturn, response.getBody());
        assertEquals(1, response.getBody().size());
        assertSame(capsule, response.getBody().get(0));
        assertEquals(1, service.requestedTypes.size());
        assertEquals(Medication.MedicationType.CAPSULE, service.requestedTypes.get(0));
    }
}
