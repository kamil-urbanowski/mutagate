package com.ciaranmckenna.medical_event_tracker.controller;

import com.ciaranmckenna.medical_event_tracker.dto.CreateMedicationRequest;
import com.ciaranmckenna.medical_event_tracker.dto.MedicationResponse;
import com.ciaranmckenna.medical_event_tracker.dto.PaginatedResponse;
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

class MedicationControllerMutaGate2Test {

    private static class StubService implements MedicationService {
        private final List<MedicationResponse> active;
        int activeCalls = 0;

        StubService(List<MedicationResponse> active) {
            this.active = active;
        }

        @Override
        public MedicationResponse createMedication(CreateMedicationRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MedicationResponse> getAllActiveMedications() {
            activeCalls++;
            return active;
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

    private static MedicationResponse response(String name) {
        return new MedicationResponse(UUID.randomUUID(), name, null,
                Medication.MedicationType.TABLET, new BigDecimal("10"), "mg",
                null, null, true, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void getAllMedicationsWrapsServiceResultsInPaginatedOkResponse() {
        List<MedicationResponse> meds = List.of(response("A"), response("B"));
        StubService service = new StubService(meds);
        MedicationController controller = new MedicationController(service);

        ResponseEntity<PaginatedResponse<MedicationResponse>> result =
                controller.getAllMedications(0, 20);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        PaginatedResponse<MedicationResponse> body = result.getBody();
        assertNotNull(body);
        assertEquals(1, service.activeCalls);
        assertEquals(meds, body.content());
        assertEquals(2, body.totalElements());
        assertEquals(0, body.page());
        assertEquals(20, body.size());
    }
}
