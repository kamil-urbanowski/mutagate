package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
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

class MedicationDosageSpecificationMutaGate33Test {

    private static Object objectMethod(Object proxy, Method method, Object[] args, String name) {
        switch (method.getName()) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return name;
            default:
                return null;
        }
    }

    private static Predicate newPredicate(String name) {
        InvocationHandler handler = (proxy, method, args) -> objectMethod(proxy, method, args, name);
        return (Predicate) Proxy.newProxyInstance(
                Predicate.class.getClassLoader(), new Class<?>[]{Predicate.class}, handler);
    }

    @Test
    @SuppressWarnings("unchecked")
    void isUpcomingReturnsCombinedPredicateFromCriteriaBuilder() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime to = LocalDateTime.of(2026, 1, 1, 20, 0);

        Predicate equalPredicate = newPredicate("equalPredicate");
        Predicate betweenPredicate = newPredicate("betweenPredicate");
        Predicate andPredicate = newPredicate("andPredicate");
        List<Object> andArgs = new ArrayList<>();
        List<Object> betweenArgs = new ArrayList<>();

        InvocationHandler pathHandler = (proxy, method, args) -> objectMethod(proxy, method, args, "path");
        Path<Object> path = (Path<Object>) Proxy.newProxyInstance(
                Path.class.getClassLoader(), new Class<?>[]{Path.class}, pathHandler);

        InvocationHandler rootHandler = (proxy, method, args) -> {
            if (method.getName().equals("get")) {
                return path;
            }
            return objectMethod(proxy, method, args, "root");
        };
        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                Root.class.getClassLoader(), new Class<?>[]{Root.class}, rootHandler);

        InvocationHandler cbHandler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "equal":
                    return equalPredicate;
                case "between":
                    betweenArgs.add(args[1]);
                    betweenArgs.add(args[2]);
                    return betweenPredicate;
                case "and":
                    if (args.length == 1 && args[0] instanceof Object[]) {
                        for (Object p : (Object[]) args[0]) {
                            andArgs.add(p);
                        }
                    } else {
                        for (Object p : args) {
                            andArgs.add(p);
                        }
                    }
                    return andPredicate;
                default:
                    return objectMethod(proxy, method, args, "cb");
            }
        };
        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                CriteriaBuilder.class.getClassLoader(), new Class<?>[]{CriteriaBuilder.class}, cbHandler);

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isUpcoming(from, to);
        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(andPredicate, result);
        assertEquals(2, andArgs.size());
        assertSame(equalPredicate, andArgs.get(0));
        assertSame(betweenPredicate, andArgs.get(1));
        assertEquals(List.of(from, to), betweenArgs);
    }
}
