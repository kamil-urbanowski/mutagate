package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.repository.MedicalEventRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventServiceImplMutaGate7Test {

    @Test
    void nullSortByDefaultsToEventTimeSortProperty() {
        MedicalEventRepository repository = mock(MedicalEventRepository.class);
        MedicalEventServiceImpl service = new MedicalEventServiceImpl(repository);

        Page<MedicalEvent> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        service.getMedicalEventsByPatientIdPaginated(UUID.randomUUID(), 0, 10, null, "ASC");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(any(Specification.class), captor.capture());

        Sort.Order order = captor.getValue().getSort().getOrderFor("eventTime");
        assertNotNull(order);
        assertEquals("eventTime", order.getProperty());
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }
}
