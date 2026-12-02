package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate4Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, (p, m, a) -> {
                    switch (m.getName()) {
                        case "hashCode":
                            return System.identityHashCode(p);
                        case "equals":
                            return p == a[0];
                        case "toString":
                            return type.getSimpleName() + "Proxy";
                        default:
                            return handler.invoke(p, m, a);
                    }
                });
    }

    @Test
    @SuppressWarnings("unchecked")
    void hasPatientIdBuildsEqualityPredicateOnPatientId() {
        UUID patientId = UUID.randomUUID();

        Path<Object> patientPath = proxy(Path.class, (p, m, a) -> null);
        Predicate expected = proxy(Predicate.class, (p, m, a) -> null);

        List<String> requestedAttributes = new ArrayList<>();
        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                requestedAttributes.add((String) a[0]);
                return patientPath;
            }
            return null;
        });

        List<Object> equalArgs = new ArrayList<>();
        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getName().equals("equal")) {
                equalArgs.add(a[0]);
                equalArgs.add(a[1]);
                return expected;
            }
            return null;
        });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasPatientId(patientId);
        assertNotNull(spec);

        Predicate result = spec.toPredicate(root, (CriteriaQuery<?>) null, cb);

        assertSame(expected, result);
        assertEquals(List.of("patientId"), requestedAttributes);
        assertEquals(2, equalArgs.size());
        assertSame(patientPath, equalArgs.get(0));
        assertEquals(patientId, equalArgs.get(1));
    }
}
