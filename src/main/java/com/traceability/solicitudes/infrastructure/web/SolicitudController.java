package com.traceability.solicitudes.infrastructure.web;

import com.traceability.solicitudes.application.facade.SolicitudFacade;
import com.traceability.solicitudes.application.ports.in.SolicitudUseCase;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import com.traceability.solicitudes.infrastructure.web.dto.SolicitudRequestDTO;
import com.traceability.solicitudes.infrastructure.web.dto.SolicitudResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/solicitudes")
@Tag(name = "Solicitudes", description = "Endpoints para la gestion de solicitudes del arquetipo")
@SecurityRequirement(name = "bearerAuth")
public class SolicitudController {

    private final SolicitudUseCase solicitudUseCase;
    private final SolicitudFacade solicitudFacade;

    public SolicitudController(SolicitudUseCase solicitudUseCase, SolicitudFacade solicitudFacade) {
        this.solicitudUseCase = solicitudUseCase;
        this.solicitudFacade = solicitudFacade;
    }

    @PostMapping
    @Operation(summary = "Crear una nueva solicitud", description = "Registra una solicitud y publica notificaciones y auditoria")
    public ResponseEntity<SolicitudResponseDTO> crear(@Valid @RequestBody SolicitudRequestDTO request) {
        // Delegates orchestration to Facade Layer
        Solicitud creada = solicitudFacade.crearSolicitud(request.getUsuarioId(), request.getDescripcion(), request.getMonto());
        return new ResponseEntity<>(SolicitudResponseDTO.fromDomain(creada), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener solicitud por ID", description = "Retorna una solicitud filtrando por ID. Utiliza L1/L2 Caching.")
    public ResponseEntity<SolicitudResponseDTO> obtenerPorId(@PathVariable String id) {
        return solicitudUseCase.obtenerSolicitudPorId(id)
                .map(s -> ResponseEntity.ok(SolicitudResponseDTO.fromDomain(s)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar solicitudes paginadas", description = "Obtiene listado paginado de solicitudes registradas")
    public ResponseEntity<List<SolicitudResponseDTO>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<SolicitudResponseDTO> list = solicitudUseCase.listarSolicitudes(page, size).stream()
                .map(SolicitudResponseDTO::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('COORDINADOR', 'GERENTE')")
    @Operation(summary = "Cambiar el estado de una solicitud", description = "Flujo protegido mediante RBAC para coordinadores o gerentes")
    public ResponseEntity<SolicitudResponseDTO> cambiarEstado(
            @PathVariable String id,
            @RequestParam SolicitudState estado,
            Principal principal) {
        String adminUser = principal != null ? principal.getName() : "GATEWAY_ADMIN";
        Solicitud actualizada = solicitudFacade.cambiarEstado(id, estado, adminUser);
        return ResponseEntity.ok(SolicitudResponseDTO.fromDomain(actualizada));
    }
}
