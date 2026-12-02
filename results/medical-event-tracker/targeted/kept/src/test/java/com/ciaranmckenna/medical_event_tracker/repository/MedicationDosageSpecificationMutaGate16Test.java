package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate16Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, handler);
    }

    private static Object objectMethod(Object self, java.lang.reflect.Method m, Object[] args) {
        switch (m.getName()) {
            case "hashCode":
                return System.identityHashCode(self);
            case "equals":
                return self == args[0];
            case "toString":
                return "proxy";
            default:
                return null;
        }
    }

    @Test
    void createSpecificationReturnsCombinedPredicateFromCriteriaBuilder() {
        UUID patientId = UUID.randomUUID();
        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);

        Predicate simplePredicate = proxy(Predicate.class,
                (self, m, args) -> objectMethod(self, m, args));
        Predicate combined = proxy(Predicate.class,
                (self, m, args) -> objectMethod(self, m, args));

        AtomicInteger andArraySize = new AtomicInteger(-1);

        Path<?> path = proxy(Path.class, (self, m, args) -> {
            if (m.getName().equals("in")) {
                return simplePredicate;
            }
            return objectMethod(self, m, args);
        });

        Root<MedicationDosage> root = proxy(Root.class, (self, m, args) -> {
            if (m.getName().equals("get")) {
                return path;
            }
            return objectMethod(self, m, args);
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (self, m, args) -> {
            switch (m.getName()) {
                case "equal":
                    return simplePredicate;
                case "and":
                    if (args != null && args.length == 1 && args[0] instanceof Predicate[]) {
                        andArraySize.set(((Predicate[]) args[0]).length);
                    }
                    return combined;
                default:
                    return objectMethod(self, m, args);
            }
        });

        Specification<MedicationDosage> spec =
                MedicationDosageSpecification.createSpecification(request);
        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(combined, result);
        assertEquals(1, andArraySize.get());
    }
}
