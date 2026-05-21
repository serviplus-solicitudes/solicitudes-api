package com.traceability.solicitudes.infrastructure.web.dto;

import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudResponseDTO {
    private String id;
    private String usuarioId;
    private String descripcion;
    private BigDecimal monto;
    private SolicitudState estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public static SolicitudResponseDTO fromDomain(Solicitud domain) {
        return SolicitudResponseDTO.builder()
                .id(domain.getId())
                .usuarioId(domain.getUsuarioId())
                .descripcion(domain.getDescripcion())
                .monto(domain.getMonto())
                .estado(domain.getEstado())
                .fechaCreacion(domain.getFechaCreacion())
                .fechaActualizacion(domain.getFechaActualizacion())
                .build();
    }
}
