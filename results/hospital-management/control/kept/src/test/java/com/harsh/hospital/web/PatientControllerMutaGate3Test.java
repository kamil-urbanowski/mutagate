package com.harsh.hospital.web;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.dto.PatientDtos.PatientResponse;
import com.harsh.hospital.service.MedicalRecordService;
import com.harsh.hospital.service.PatientService;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;

class PatientControllerMutaGate3Test {

    private static class RecordingPatientService extends PatientService {
        Pageable received;
        int calls;
        Page<PatientResponse> toReturn;

        RecordingPatientService() {
            super(null, null);
        }

        @Override
        public Page<PatientResponse> list(Pageable pageable) {
            calls++;
            received = pageable;
            return toReturn;
        }
    }

    @Test
    void listDelegatesPageableToServiceAndDeclaresAdminOnlyAndPagingDefaults() throws Exception {
        RecordingPatientService service = new RecordingPatientService();
        PatientResponse response = new PatientResponse(
                7L, "Jane Doe", "jane@example.com", "555-0100", LocalDate.of(1990, 1, 2), "F");
        Pageable pageable = PageRequest.of(2, 5);
        service.toReturn = new PageImpl<>(List.of(response), pageable, 11);

        PatientController controller = new PatientController(service, new MedicalRecordService(null, null, null, null));

        Page<PatientResponse> result = controller.list(pageable);

        assertEquals(1, service.calls);
        assertSame(pageable, service.received);
        assertSame(service.toReturn, result);
        assertEquals(11, result.getTotalElements());
        assertEquals(response, result.getContent().get(0));

        Method method = PatientController.class.getMethod("list", Pageable.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuthorize);
        assertEquals("hasRole('ADMIN')", preAuthorize.value());

        PageableDefault defaults = method.getParameters()[0].getAnnotation(PageableDefault.class);
        assertNotNull(defaults);
        assertEquals(20, defaults.size());
        assertArrayEquals(new String[] {"fullName"}, defaults.sort());
    }
}
