package com.traceability.solicitudes.application.ports.in;

import java.util.concurrent.CompletableFuture;

public interface ExportUseCase {
    CompletableFuture<String> solicitarExportacion(String usuarioId, String formato, String filtros);
}
