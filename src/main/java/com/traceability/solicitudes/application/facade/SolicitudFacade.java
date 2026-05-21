package com.traceability.solicitudes.application.facade;

import com.traceability.solicitudes.application.services.AuditServiceImpl;
import com.traceability.solicitudes.application.services.NotificationServiceImpl;
import com.traceability.solicitudes.application.services.SolicitudServiceImpl;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SolicitudFacade {

    private final SolicitudServiceImpl solicitudService;
    private final AuditServiceImpl auditService;
    private final NotificationServiceImpl notificationService;

    public SolicitudFacade(SolicitudServiceImpl solicitudService, AuditServiceImpl auditService, NotificationServiceImpl notificationService) {
        this.solicitudService = solicitudService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    public Solicitud crearSolicitud(String usuarioId, String descripcion, BigDecimal monto) {
        Solicitud solicitud = solicitudService.crearSolicitud(usuarioId, descripcion, monto);
        
        // Audit Action
        Map<String, Object> detalles = new HashMap<>();
        detalles.put("solicitudId", solicitud.getId());
        detalles.put("monto", monto);
        auditService.registrarAccion(usuarioId, "CREAR_SOLICITUD", detalles);
        
        // Asynchronous Notification via SMTP Port
        String mensaje = String.format("Estimado usuario, su solicitud con ID %s ha sido registrada correctamente en el sistema.", solicitud.getId());
        notificationService.enviarNotificacionAsync("user_" + usuarioId + "@traceability.com", "Registro de Solicitud Exitosa", mensaje);
        
        return solicitud;
    }

    public Solicitud cambiarEstado(String id, SolicitudState nuevoEstado, String adminUsuarioId) {
        Solicitud solicitud = solicitudService.cambiarEstado(id, nuevoEstado);
        
        // Audit Action
        Map<String, Object> detalles = new HashMap<>();
        detalles.put("solicitudId", id);
        detalles.put("nuevoEstado", nuevoEstado);
        detalles.put("adminUsuarioId", adminUsuarioId);
        auditService.registrarAccion(adminUsuarioId, "CAMBIO_ESTADO_SOLICITUD", detalles);
        
        // Notification
        String mensaje = String.format("Estimado usuario, su solicitud con ID %s ha cambiado de estado a: %s.", id, nuevoEstado);
        notificationService.enviarNotificacionAsync("user_" + solicitud.getUsuarioId() + "@traceability.com", "Actualizacion de Solicitud", mensaje);
        
        return solicitud;
    }
}
