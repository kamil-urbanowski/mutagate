package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Proxy;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate27Test {

    @Test
    void hasSchedulesReturnsConjunctionForNullOrEmptySchedules() {
        Predicate sentinel = (Predicate) Proxy.newProxyInstance(
                Predicate.class.getClassLoader(),
                new Class<?>[]{Predicate.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "sentinel";
                    }
                    return null;
                });

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                CriteriaBuilder.class.getClassLoader(),
                new Class<?>[]{CriteriaBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("conjunction")) {
                        return sentinel;
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "cb";
                    }
                    return null;
                });

        Specification<MedicationDosage> nullSpec = MedicationDosageSpecification.hasSchedules(null);
        assertSame(sentinel, nullSpec.toPredicate(null, null, cb));

        Specification<MedicationDosage> emptySpec =
                MedicationDosageSpecification.hasSchedules(new ArrayList<DosageSchedule>());
        assertSame(sentinel, emptySpec.toPredicate(null, null, cb));
    }
}
