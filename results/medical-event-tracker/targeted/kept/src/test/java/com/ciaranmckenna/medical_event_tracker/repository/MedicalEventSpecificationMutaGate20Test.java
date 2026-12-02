package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class MedicalEventSpecificationMutaGate20Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasMedicationIds_returnsConjunctionForNullOrEmpty_andInPredicateForNonEmpty() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path path = mock(Path.class);
        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);

        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        doReturn(conjunction).when(cb).conjunction();
        doReturn(path).when(root).get("medicationId");
        doReturn(inPredicate).when(path).in(ids);

        Predicate forNull = MedicalEventSpecification.hasMedicationIds(null)
                .toPredicate(root, query, cb);
        Predicate forEmpty = MedicalEventSpecification.hasMedicationIds(new ArrayList<>())
                .toPredicate(root, query, cb);
        Predicate forIds = MedicalEventSpecification.hasMedicationIds(ids)
                .toPredicate(root, query, cb);

        assertSame(conjunction, forNull);
        assertSame(conjunction, forEmpty);
        assertSame(inPredicate, forIds);
    }
}
