package com.traceability.solicitudes.infrastructure.web;

import com.traceability.solicitudes.application.ports.in.ExportUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exports")
@Tag(name = "Exportaciones", description = "Endpoints para la generacion asincrona de reportes")
public class ExportController {

    private final ExportUseCase exportUseCase;

    public ExportController(ExportUseCase exportUseCase) {
        this.exportUseCase = exportUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COORDINADOR', 'GERENTE')")
    @Operation(summary = "Solicitar exportacion asincrona", description = "Agenda la exportacion de solicitudes a formato PDF, EXCEL o CSV (HU-06)")
    public ResponseEntity<Map<String, Object>> solicitarExportar(
            @RequestParam String formato,
            @RequestParam(required = false, defaultValue = "") String filtros,
            Principal principal) {
        
        String usuarioId = principal != null ? principal.getName() : "COORDINADOR_USER";
        String ticketId = UUID.randomUUID().toString();
        
        // Triggers the @Async task in background thread pool
        exportUseCase.solicitarExportacion(usuarioId, formato, filtros)
                .thenAccept(fileUrl -> {
                    // Here you would typically notify the user or update a database status.
                    // For the archetype, we print the success callback in console.
                    System.out.println("🔔 Asynchronous export completed! File available at: " + fileUrl);
                });
        
        Map<String, Object> response = new HashMap<>();
        response.put("ticketId", ticketId);
        response.put("status", "ACEPTADA");
        response.put("mensaje", "La exportacion ha sido agendada en segundo plano con exito.");
        response.put("formato", formato.toUpperCase());
        
        return new ResponseEntity<>(response, HttpStatus.ACCEPTED);
    }
}
