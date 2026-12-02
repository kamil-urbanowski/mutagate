package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate4Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasMedicationIds_returnsUsableSpecification() {
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path path = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        when(root.get("medicationId")).thenReturn(path);
        when(path.in(ids)).thenReturn(inPredicate);
        when(cb.conjunction()).thenReturn(conjunction);

        Specification<MedicalEvent> withIds = MedicalEventSpecification.hasMedicationIds(ids);
        assertNotNull(withIds);
        assertSame(inPredicate, withIds.toPredicate(root, query, cb));

        Specification<MedicalEvent> withNull = MedicalEventSpecification.hasMedicationIds(null);
        assertNotNull(withNull);
        assertSame(conjunction, withNull.toPredicate(root, query, cb));
    }
}
