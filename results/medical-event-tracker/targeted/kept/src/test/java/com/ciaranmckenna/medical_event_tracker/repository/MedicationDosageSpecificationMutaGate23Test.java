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
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate23Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] {type},
                (p, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "hashCode":
                                return System.identityHashCode(p);
                            case "equals":
                                return p == args[0];
                            default:
                                return type.getSimpleName() + "Proxy";
                        }
                    }
                    return handler.invoke(p, method, args);
                });
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasMedicationIdsReturnsInPredicateForNonEmptyList() {
        Predicate inPredicate = proxy(Predicate.class, (p, m, a) -> null);
        AtomicReference<Object> capturedIds = new AtomicReference<>();
        AtomicReference<Object> requestedAttribute = new AtomicReference<>();

        Path path = proxy(Path.class, (p, m, a) -> {
            if (m.getName().equals("in")) {
                capturedIds.set(a[0]);
                return inPredicate;
            }
            return null;
        });

        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                requestedAttribute.set(a[0]);
                return path;
            }
            return null;
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> null);
        CriteriaQuery<?> query = proxy(CriteriaQuery.class, (p, m, a) -> null);

        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasMedicationIds(ids);
        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
        assertSame(inPredicate, result);
        assertEquals("medicationId", requestedAttribute.get());
        assertSame(ids, capturedIds.get());
    }
}
