package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate29Test {

    private static Object handleObjectMethod(Object proxy, String name, Object[] args) {
        switch (name) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return "fake@" + System.identityHashCode(proxy);
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T fake(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    @Test
    @SuppressWarnings("unchecked")
    void isAdministeredReturnsConjunctionForNullAndEqualForNonNull() {
        Predicate conjunctionMarker = fake(Predicate.class,
                (p, m, a) -> handleObjectMethod(p, m.getName(), a));
        Predicate equalMarker = fake(Predicate.class,
                (p, m, a) -> handleObjectMethod(p, m.getName(), a));

        List<String> calls = new ArrayList<>();
        List<Object[]> equalArgs = new ArrayList<>();
        List<String> pathNames = new ArrayList<>();

        Path<Object> path = fake(Path.class,
                (p, m, a) -> handleObjectMethod(p, m.getName(), a));

        Root<MedicationDosage> root = fake(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                pathNames.add(String.valueOf(a[0]));
                return path;
            }
            return handleObjectMethod(p, m.getName(), a);
        });

        CriteriaBuilder cb = fake(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getName().equals("conjunction")) {
                calls.add("conjunction");
                return conjunctionMarker;
            }
            if (m.getName().equals("equal")) {
                calls.add("equal");
                equalArgs.add(a);
                return equalMarker;
            }
            return handleObjectMethod(p, m.getName(), a);
        });

        // null -> conjunction, no equality predicate, no attribute access
        Predicate nullResult = MedicationDosageSpecification.isAdministered(null)
                .toPredicate(root, null, cb);
        assertSame(conjunctionMarker, nullResult);
        assertEquals(List.of("conjunction"), calls);
        assertTrue(pathNames.isEmpty());

        // non-null -> equal(root.get("administered"), value)
        calls.clear();
        Predicate trueResult = MedicationDosageSpecification.isAdministered(Boolean.TRUE)
                .toPredicate(root, null, cb);
        assertSame(equalMarker, trueResult);
        assertEquals(List.of("equal"), calls);
        assertEquals(List.of("administered"), pathNames);
        assertSame(path, equalArgs.get(0)[0]);
        assertEquals(Boolean.TRUE, equalArgs.get(0)[1]);
    }
}
