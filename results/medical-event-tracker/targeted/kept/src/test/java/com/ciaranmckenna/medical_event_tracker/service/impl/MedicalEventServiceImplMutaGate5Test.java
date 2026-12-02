package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventServiceImplMutaGate5Test {

    @Test
    @SuppressWarnings("unchecked")
    void validateSortField_mapsKnownFieldsAndDefaultsNullAndBlank() {
        MedicalEventRepository repository = mock(MedicalEventRepository.class);
        Page<MedicalEvent> emptyPage = new PageImpl<>(List.<MedicalEvent>of(), PageRequest.of(0, 10), 0);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(emptyPage);

        MedicalEventServiceImpl service = new MedicalEventServiceImpl(repository);
        UUID patientId = UUID.randomUUID();

        service.getMedicalEventsByPatientIdPaginated(patientId, 0, 10, "title", "ASC");
        service.getMedicalEventsByPatientIdPaginated(patientId, 0, 10, null, "ASC");
        service.getMedicalEventsByPatientIdPaginated(patientId, 0, 10, "   ", "ASC");
        service.getMedicalEventsByPatientIdPaginated(patientId, 0, 10, "created_at", "ASC");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(4)).findAll(any(Specification.class), captor.capture());
        List<Pageable> pageables = captor.getAllValues();

        assertEquals("title", pageables.get(0).getSort().iterator().next().getProperty());
        assertEquals("eventTime", pageables.get(1).getSort().iterator().next().getProperty());
        assertEquals("eventTime", pageables.get(2).getSort().iterator().next().getProperty());
        assertEquals("createdAt", pageables.get(3).getSort().iterator().next().getProperty());
    }
}
