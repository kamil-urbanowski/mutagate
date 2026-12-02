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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class MedicalEventSpecificationMutaGate22Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasMedicationIds_returnsInPredicateFromMedicationIdPath() {
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<Object> path = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);

        doReturn(path).when(root).get("medicationId");
        doReturn(inPredicate).when(path).in(ids);

        Specification<MedicalEvent> spec = MedicalEventSpecification.hasMedicationIds(ids);
        Predicate result = spec.toPredicate(root, query, cb);

        assertSame(inPredicate, result);
    }
}
