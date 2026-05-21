package com.traceability.solicitudes.application.services;

import static org.mockito.Mockito.*;

import com.traceability.solicitudes.application.ports.out.AuditPort;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuditServiceImplTest {

    @Mock
    private AuditPort auditPort;

    @InjectMocks
    private AuditServiceImpl service;

    @Test
    void should_trigger_audit_port_successfully() {
        // Arrange
        String userId = "usr-admin";
        String action = "TEST_ACTION";
        Map<String, Object> details = Map.of("key", "value");

        // Act
        service.registrarAccion(userId, action, details);

        // Assert
        verify(auditPort, times(1)).registrarAccion(userId, action, details);
    }
}
