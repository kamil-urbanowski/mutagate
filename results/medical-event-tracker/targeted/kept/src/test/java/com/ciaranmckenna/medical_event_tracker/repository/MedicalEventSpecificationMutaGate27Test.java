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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate27Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasSeverities_withSeverities_returnsInPredicateFromSeverityPath() {
        List<MedicalEventSeverity> severities =
                List.of(MedicalEventSeverity.SEVERE, MedicalEventSeverity.CRITICAL);

        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Path severityPath = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);

        when(root.get("severity")).thenReturn(severityPath);
        when(severityPath.in(severities)).thenReturn(inPredicate);

        Specification<MedicalEvent> specification = MedicalEventSpecification.hasSeverities(severities);
        Predicate result = specification.toPredicate(root, query, criteriaBuilder);

        assertSame(inPredicate, result);
    }
}
