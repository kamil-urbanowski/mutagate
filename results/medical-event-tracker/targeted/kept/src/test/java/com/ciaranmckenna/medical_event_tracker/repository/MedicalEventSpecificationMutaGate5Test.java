package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate5Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasSeverities_returnsWorkingSpecification() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<Object> severityPath = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        List<MedicalEventSeverity> severities =
                List.of(MedicalEventSeverity.SEVERE, MedicalEventSeverity.CRITICAL);

        when(root.<Object>get("severity")).thenReturn(severityPath);
        when(severityPath.in(severities)).thenReturn(inPredicate);
        when(cb.conjunction()).thenReturn(conjunction);

        Specification<MedicalEvent> spec = MedicalEventSpecification.hasSeverities(severities);
        assertNotNull(spec);
        assertSame(inPredicate, spec.toPredicate(root, query, cb));
        verify(root).get("severity");

        Specification<MedicalEvent> emptySpec = MedicalEventSpecification.hasSeverities(List.of());
        assertNotNull(emptySpec);
        assertSame(conjunction, emptySpec.toPredicate(root, query, cb));
    }
}
