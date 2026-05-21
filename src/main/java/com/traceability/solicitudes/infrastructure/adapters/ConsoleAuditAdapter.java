package com.traceability.solicitudes.infrastructure.adapters;

import com.traceability.solicitudes.application.ports.out.AuditPort;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ConsoleAuditAdapter implements AuditPort {

    @Override
    public void registrarAccion(String usuarioId, String accion, Map<String, Object> detalles) {
        log.info("-------------------------------------------------------------------------");
        log.info("🛡️  [AUDIT TRAIL LOG] Immutable Event Registered in Audit Trail...");
        log.info("🛡️  Timestamp: {}", LocalDateTime.now());
        log.info("🛡️  Operator/User ID: {}", usuarioId);
        log.info("🛡️  Action: {}", accion);
        log.info("🛡️  Details: {}", detalles);
        log.info("-------------------------------------------------------------------------");
    }
}
