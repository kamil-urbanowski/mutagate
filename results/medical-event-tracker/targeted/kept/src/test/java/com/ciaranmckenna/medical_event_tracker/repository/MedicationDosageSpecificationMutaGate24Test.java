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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate24Test {

    private static Object handleObjectMethod(Object proxy, java.lang.reflect.Method method, Object[] args) {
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

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate24Test.class.getClassLoader(),
                new Class<?>[] {type},
                handler);
    }

    @Test
    void hasPatientIdBuildsEqualityPredicateOnPatientIdAttribute() {
        UUID patientId = UUID.randomUUID();

        List<Object> getCalls = new ArrayList<>();
        List<Object[]> equalCalls = new ArrayList<>();

        Predicate expectedPredicate = proxy(Predicate.class,
                (p, m, a) -> handleObjectMethod(p, m, a));
        Path<?> patientIdPath = proxy(Path.class,
                (p, m, a) -> handleObjectMethod(p, m, a));

        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                getCalls.add(a[0]);
                return patientIdPath;
            }
            return handleObjectMethod(p, m, a);
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getName().equals("equal")) {
                equalCalls.add(a);
                return expectedPredicate;
            }
            return handleObjectMethod(p, m, a);
        });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasPatientId(patientId);
        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(expectedPredicate, result);
        assertEquals(1, getCalls.size());
        assertEquals("patientId", getCalls.get(0));
        assertEquals(1, equalCalls.size());
        assertSame(patientIdPath, equalCalls.get(0)[0]);
        assertEquals(patientId, equalCalls.get(0)[1]);
    }
}
