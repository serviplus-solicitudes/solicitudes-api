package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.application.ports.out.AuditPort;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AuditServiceImpl {

    private final AuditPort auditPort;

    public AuditServiceImpl(AuditPort auditPort) {
        this.auditPort = auditPort;
    }

    public void registrarAccion(String usuarioId, String accion, Map<String, Object> detalles) {
        auditPort.registrarAccion(usuarioId, accion, detalles);
    }
}
