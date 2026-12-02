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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate7Test {

    private static Object objectMethod(Object proxy, java.lang.reflect.Method method, Object[] args) {
        switch (method.getName()) {
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return "proxy@" + System.identityHashCode(proxy);
            default:
                return null;
        }
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate7Test.class.getClassLoader(),
                new Class<?>[]{type}, handler));
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void isMissedBuildsAndOfNotAdministeredAndBeforeCutoff() {
        LocalDateTime cutoff = LocalDateTime.of(2024, 5, 1, 12, 0);

        Predicate equalPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m, a));
        Predicate lessThanPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m, a));
        Predicate andPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m, a));

        List<String> pathNames = new ArrayList<>();
        List<Object> equalArgs = new ArrayList<>();
        List<Object> lessThanArgs = new ArrayList<>();
        List<Object> andArgs = new ArrayList<>();

        Path<Object> path = proxy(Path.class, (p, m, a) -> objectMethod(p, m, a));

        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                pathNames.add((String) a[0]);
                return path;
            }
            return objectMethod(p, m, a);
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            switch (m.getName()) {
                case "equal":
                    equalArgs.add(a[1]);
                    return equalPredicate;
                case "lessThan":
                    lessThanArgs.add(a[1]);
                    return lessThanPredicate;
                case "and":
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
                    return objectMethod(p, m, a);
            }
        });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isMissed(cutoff);
        assertNotNull(spec);

        Predicate result = spec.toPredicate(root, null, cb);

        assertSame(andPredicate, result);
        assertEquals(List.of("administered", "administrationTime"), pathNames);
        assertEquals(List.of(false), equalArgs);
        assertEquals(List.of(cutoff), lessThanArgs);
        assertEquals(2, andArgs.size());
        assertSame(equalPredicate, andArgs.get(0));
        assertSame(lessThanPredicate, andArgs.get(1));
    }
}
