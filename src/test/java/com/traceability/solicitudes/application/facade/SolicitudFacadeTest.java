package com.traceability.solicitudes.application.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.traceability.solicitudes.application.services.AuditServiceImpl;
import com.traceability.solicitudes.application.services.NotificationServiceImpl;
import com.traceability.solicitudes.application.services.SolicitudServiceImpl;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitudFacadeTest {

    @Mock
    private SolicitudServiceImpl solicitudService;

    @Mock
    private AuditServiceImpl auditService;

    @Mock
    private NotificationServiceImpl notificationService;

    private SolicitudFacade facade;

    @BeforeEach
    void setUp() {
        facade = new SolicitudFacade(solicitudService, auditService, notificationService);
    }

    @Test
    void should_orchestrate_creation_audit_and_notification() {
        // Arrange
        String userId = "usr-123";
        String desc = "Equipment";
        BigDecimal amount = BigDecimal.TEN;
        Solicitud expected = new Solicitud("sol-123", userId, desc, amount, SolicitudState.CREADA, null, null);

        when(solicitudService.crearSolicitud(userId, desc, amount)).thenReturn(expected);

        // Act
        Solicitud result = facade.crearSolicitud(userId, desc, amount);

        // Assert
        assertThat(result).isSameAs(expected);
        verify(solicitudService, times(1)).crearSolicitud(userId, desc, amount);
        verify(auditService, times(1)).registrarAccion(eq(userId), eq("CREAR_SOLICITUD"), any(Map.class));
        verify(notificationService, times(1)).enviarNotificacionAsync(eq("user_usr-123@traceability.com"), any(String.class), any(String.class));
    }

    @Test
    void should_orchestrate_state_changes_audit_and_notification() {
        // Arrange
        String id = "sol-123";
        String adminId = "admin-999";
        SolicitudState newState = SolicitudState.EN_PROCESO;
        Solicitud expected = new Solicitud(id, "usr-123", "Equipment", BigDecimal.TEN, newState, null, null);

        when(solicitudService.cambiarEstado(id, newState)).thenReturn(expected);

        // Act
        Solicitud result = facade.cambiarEstado(id, newState, adminId);

        // Assert
        assertThat(result).isSameAs(expected);
        verify(solicitudService, times(1)).cambiarEstado(id, newState);
        verify(auditService, times(1)).registrarAccion(eq(adminId), eq("CAMBIO_ESTADO_SOLICITUD"), any(Map.class));
        verify(notificationService, times(1)).enviarNotificacionAsync(eq("user_usr-123@traceability.com"), any(String.class), any(String.class));
    }
}
