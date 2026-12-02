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
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate19Test {

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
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

    private static Object newProxy(Class<?> type, InvocationHandler handler) {
        return Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate19Test.class.getClassLoader(),
                new Class<?>[]{type}, handler);
    }

    @SuppressWarnings("unchecked")
    @Test
    void hasDateRangeCombinesBothPredicatesAndReturnsTheAndResult() {
        Predicate andResult = (Predicate) newProxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m, a));
        List<Predicate> created = new ArrayList<>();
        List<Object> andArgs = new ArrayList<>();

        Path<Object> path = (Path<Object>) newProxy(Path.class,
                (p, m, a) -> objectMethod(p, m, a));

        Root<MedicationDosage> root = (Root<MedicationDosage>) newProxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                return path;
            }
            return objectMethod(p, m, a);
        });

        CriteriaBuilder cb = (CriteriaBuilder) newProxy(CriteriaBuilder.class, (p, m, a) -> {
            switch (m.getName()) {
                case "greaterThanOrEqualTo":
                case "lessThanOrEqualTo":
                    Predicate pred = (Predicate) newProxy(Predicate.class,
                            (pp, mm, aa) -> objectMethod(pp, mm, aa));
                    created.add(pred);
                    return pred;
                case "and":
                    for (Object arg : (Object[]) a[0]) {
                        andArgs.add(arg);
                    }
                    return andResult;
                default:
                    return objectMethod(p, m, a);
            }
        });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasDateRange(
                LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 1, 31, 0, 0));

        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(andResult, result);
        assertEquals(2, created.size());
        assertEquals(created, andArgs);
    }
}
