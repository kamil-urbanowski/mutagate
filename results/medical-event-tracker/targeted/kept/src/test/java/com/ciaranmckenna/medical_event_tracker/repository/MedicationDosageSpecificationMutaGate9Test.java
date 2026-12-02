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

class MedicationDosageSpecificationMutaGate9Test {

    private static Object stub(Class<?> type, InvocationHandler handler) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "toString":
                    return type.getSimpleName() + "Stub";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return handler.invoke(proxy, method, args);
            }
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    void nonEmptyMedicationIdsAddsInPredicate() {
        UUID patientId = UUID.randomUUID();
        List<UUID> medicationIds = List.of(UUID.randomUUID(), UUID.randomUUID());

        List<String> inPaths = new ArrayList<>();
        List<Object> inArgs = new ArrayList<>();
        List<Integer> andSizes = new ArrayList<>();

        Predicate predicate = (Predicate) stub(Predicate.class, (p, m, a) -> null);

        Root<MedicationDosage> root = (Root<MedicationDosage>) stub(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                String name = (String) a[0];
                return stub(Path.class, (pp, pm, pa) -> {
                    if (pm.getName().equals("in")) {
                        inPaths.add(name);
                        inArgs.add(pa[0]);
                        return predicate;
                    }
                    return null;
                });
            }
            return null;
        });

        CriteriaBuilder cb = (CriteriaBuilder) stub(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getName().equals("and")) {
                andSizes.add(((Predicate[]) a[0]).length);
                return predicate;
            }
            if (m.getName().equals("equal")) {
                return predicate;
            }
            return null;
        });

        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                patientId, medicationIds, null, null, null, null, 0, 20, "administrationTime", "DESC");

        Specification<MedicationDosage> spec = MedicationDosageSpecification.createSpecification(request);
        spec.toPredicate(root, null, cb);

        assertTrue(inPaths.contains("medicationId"));
        assertEquals(medicationIds, inArgs.get(inPaths.indexOf("medicationId")));
        assertEquals(1, andSizes.size());
        assertEquals(2, andSizes.get(0));
    }
}
