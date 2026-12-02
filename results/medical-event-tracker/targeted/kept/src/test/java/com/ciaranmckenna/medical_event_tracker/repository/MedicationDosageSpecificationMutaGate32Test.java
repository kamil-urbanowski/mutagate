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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate32Test {

    private static Object objectMethod(Object proxy, String name, Object[] args) {
        switch (name) {
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return "proxy";
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate32Test.class.getClassLoader(),
                new Class<?>[]{type}, handler);
    }

    @Test
    void isMissedCombinesAdministeredAndTimePredicatesWithAnd() {
        LocalDateTime cutoff = LocalDateTime.of(2024, 1, 2, 3, 4);
        List<String> calls = new ArrayList<>();
        List<Object> lessThanArgs = new ArrayList<>();
        List<Object> equalArgs = new ArrayList<>();

        Predicate equalPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m.getName(), a));
        Predicate lessPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m.getName(), a));
        Predicate andPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m.getName(), a));
        List<Object> andArgs = new ArrayList<>();

        Path<?> path = proxy(Path.class, (p, m, a) -> objectMethod(p, m.getName(), a));

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            switch (m.getName()) {
                case "equal":
                    calls.add("equal");
                    equalArgs.add(a[1]);
                    return equalPredicate;
                case "lessThan":
                    calls.add("lessThan");
                    lessThanArgs.add(a[1]);
                    return lessPredicate;
                case "and":
                    calls.add("and");
                    for (Object o : a) {
                        if (o instanceof Object[]) {
                            for (Object x : (Object[]) o) {
                                andArgs.add(x);
                            }
                        } else {
                            andArgs.add(o);
                        }
                    }
                    return andPredicate;
                default:
                    return objectMethod(p, m.getName(), a);
            }
        });

        @SuppressWarnings("unchecked")
        Root<MedicationDosage> root = (Root<MedicationDosage>) proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                return path;
            }
            return objectMethod(p, m.getName(), a);
        });

        CriteriaQuery<?> query = proxy(CriteriaQuery.class,
                (p, m, a) -> objectMethod(p, m.getName(), a));

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isMissed(cutoff);
        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
        assertSame(andPredicate, result);
        assertEquals(List.of(false), equalArgs);
        assertEquals(List.of(cutoff), lessThanArgs);
        assertEquals(2, andArgs.size());
        assertSame(equalPredicate, andArgs.get(0));
        assertSame(lessPredicate, andArgs.get(1));
    }
}
