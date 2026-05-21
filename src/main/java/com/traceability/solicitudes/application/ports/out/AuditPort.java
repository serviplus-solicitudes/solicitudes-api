package com.traceability.solicitudes.application.ports.out;

import java.util.Map;

public interface AuditPort {
    void registrarAccion(String usuarioId, String accion, Map<String, Object> detalles);
}
