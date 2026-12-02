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

class MedicationControllerMutaGate8Test {

    private static class StubMedicationService implements MedicationService {
        final List<MedicationResponse> popular;
        int popularCalls = 0;
        int otherCalls = 0;

        StubMedicationService(List<MedicationResponse> popular) {
            this.popular = popular;
        }

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            otherCalls++;
            return null;
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            otherCalls++;
            return null;
        }

        @Override
        public MedicationResponse getMedicationById(UUID id) {
            otherCalls++;
            return null;
        }

        @Override
        public MedicationResponse updateMedication(UUID id, UpdateMedicationRequest request) {
            otherCalls++;
            return null;
        }

        @Override
        public void deleteMedication(UUID id) {
            otherCalls++;
        }

        @Override
        public List<MedicationResponse> searchMedications(String searchTerm) {
            otherCalls++;
            return null;
        }

        @Override
        public List<MedicationResponse> getMedicationsByType(Medication.MedicationType type) {
            otherCalls++;
            return null;
        }

        @Override
        public List<MedicationResponse> getMostCommonlyUsedMedications() {
            popularCalls++;
            return popular;
        }

        @Override
        public boolean medicationExistsByName(String name) {
            otherCalls++;
            return false;
        }
    }

    @Test
    void getMostCommonlyUsedMedications_returnsOkWithServiceListUnchanged() {
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 10, 0);
        MedicationResponse first = new MedicationResponse(
                UUID.randomUUID(), "Ibuprofen", "Ibuprofen generic", Medication.MedicationType.TABLET,
                new BigDecimal("200.000"), "mg", "ACME", "Pain relief", true, now, now);
        MedicationResponse second = new MedicationResponse(
                UUID.randomUUID(), "Amoxicillin", null, Medication.MedicationType.CAPSULE,
                new BigDecimal("500.000"), "mg", "Pharma", "Antibiotic", true, now, now);
        List<MedicationResponse> expected = List.of(first, second);

        StubMedicationService service = new StubMedicationService(expected);
        MedicationController controller = new MedicationController(service);

        ResponseEntity<List<MedicationResponse>> response = controller.getMostCommonlyUsedMedications();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        assertEquals(2, response.getBody().size());
        assertSame(first, response.getBody().get(0));
        assertSame(second, response.getBody().get(1));
        assertEquals(1, service.popularCalls);
        assertEquals(0, service.otherCalls);
    }
}
