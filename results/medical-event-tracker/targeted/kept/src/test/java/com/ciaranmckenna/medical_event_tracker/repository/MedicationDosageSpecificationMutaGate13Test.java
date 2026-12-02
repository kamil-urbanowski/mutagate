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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate13Test {

    private static class PathHandler implements InvocationHandler {
        final String name;

        PathHandler(String name) {
            this.name = name;
        }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            switch (method.getName()) {
                case "toString":
                    return "path:" + name;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    if (method.getReturnType() == Predicate.class) {
                        return predicate();
                    }
                    return null;
            }
        }
    }

    private static Predicate predicate() {
        return (Predicate) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate13Test.class.getClassLoader(),
                new Class<?>[]{Predicate.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            return "predicate";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });
    }

    @SuppressWarnings("unchecked")
    private static List<Object[]> run(MedicationDosageSearchRequest request) {
        List<Object[]> equalCalls = new ArrayList<>();

        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate13Test.class.getClassLoader(),
                new Class<?>[]{Root.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            return "root";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "get":
                            return Proxy.newProxyInstance(
                                    MedicationDosageSpecificationMutaGate13Test.class.getClassLoader(),
                                    new Class<?>[]{Path.class},
                                    new PathHandler(String.valueOf(args[0])));
                        default:
                            return null;
                    }
                });

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate13Test.class.getClassLoader(),
                new Class<?>[]{CriteriaBuilder.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            return "cb";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "equal":
                            equalCalls.add(new Object[]{args[0].toString(), args[1]});
                            return predicate();
                        default:
                            if (method.getReturnType() == Predicate.class) {
                                return predicate();
                            }
                            return null;
                    }
                });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.createSpecification(request);
        spec.toPredicate(root, null, cb);
        return equalCalls;
    }

    @Test
    void administeredFilterAppliedOnlyWhenProvided() {
        UUID patientId = UUID.randomUUID();

        MedicationDosageSearchRequest withAdministered = new MedicationDosageSearchRequest(
                patientId, null, null, Boolean.TRUE, null, null, null, null, null, null);
        List<Object[]> calls = run(withAdministered);

        assertEquals(2, calls.size());
        assertEquals("path:patientId", calls.get(0)[0]);
        assertEquals(patientId, calls.get(0)[1]);
        assertEquals("path:administered", calls.get(1)[0]);
        assertEquals(Boolean.TRUE, calls.get(1)[1]);

        MedicationDosageSearchRequest withoutAdministered = new MedicationDosageSearchRequest(
                patientId, null, null, null, null, null, null, null, null, null);
        List<Object[]> callsNull = run(withoutAdministered);

        assertEquals(1, callsNull.size());
        assertTrue(callsNull.stream().noneMatch(c -> "path:administered".equals(c[0])));
    }
}
