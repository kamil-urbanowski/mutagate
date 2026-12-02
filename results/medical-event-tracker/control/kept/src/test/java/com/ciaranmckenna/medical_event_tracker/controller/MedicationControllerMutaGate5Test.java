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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationControllerMutaGate5Test {

    private static class StubMedicationService implements MedicationService {
        final List<String> searchTerms = new ArrayList<>();
        List<MedicationResponse> result = new ArrayList<>();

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
            searchTerms.add(searchTerm);
            return result;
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
    void searchMedicationsDelegatesQueryToServiceAndReturnsOkWithServiceResult() {
        StubMedicationService service = new StubMedicationService();
        MedicationResponse response = new MedicationResponse(
                UUID.randomUUID(), "Aspirin", "Acetylsalicylic acid",
                Medication.MedicationType.TABLET, new BigDecimal("100.000"), "mg",
                "Bayer", "Pain relief", true,
                LocalDateTime.of(2024, 1, 1, 10, 0), LocalDateTime.of(2024, 1, 2, 10, 0));
        List<MedicationResponse> expected = List.of(response);
        service.result = expected;

        MedicationController controller = new MedicationController(service);

        ResponseEntity<List<MedicationResponse>> result = controller.searchMedications("aspirin");

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(expected, result.getBody());
        assertEquals(1, service.searchTerms.size());
        assertEquals("aspirin", service.searchTerms.get(0));

        ResponseEntity<List<MedicationResponse>> nullResult = controller.searchMedications(null);

        assertEquals(HttpStatus.OK, nullResult.getStatusCode());
        assertSame(expected, nullResult.getBody());
        assertEquals(2, service.searchTerms.size());
        assertNull(service.searchTerms.get(1));
    }
}
