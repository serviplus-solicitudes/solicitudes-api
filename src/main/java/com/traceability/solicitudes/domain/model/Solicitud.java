package com.traceability.solicitudes.domain.model;

import com.traceability.solicitudes.domain.exception.DomainException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class Solicitud {
    private final String id;
    private final String usuarioId;
    private final String descripcion;
    private final BigDecimal monto;
    private final SolicitudState estado;
    private final LocalDateTime fechaCreacion;
    private final LocalDateTime fechaActualizacion;

    public Solicitud(String id, String usuarioId, String descripcion, BigDecimal monto, SolicitudState estado, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        if (id == null || id.isBlank()) {
            throw new DomainException("El ID de la solicitud no puede estar vacio");
        }
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new DomainException("El ID de usuario no puede estar vacio");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new DomainException("La descripcion no puede estar vacia");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException("El monto no puede ser negativo");
        }
        this.id = id;
        this.usuarioId = usuarioId;
        this.descripcion = descripcion;
        this.monto = monto;
        this.estado = estado != null ? estado : SolicitudState.CREADA;
        this.fechaCreacion = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
        this.fechaActualizacion = fechaActualizacion != null ? fechaActualizacion : LocalDateTime.now();
    }

    public Solicitud iniciarProcesamiento() {
        if (this.estado != SolicitudState.CREADA) {
            throw new DomainException("Solo se pueden procesar solicitudes en estado CREADA");
        }
        return this.toBuilder()
                .estado(SolicitudState.EN_PROCESO)
                .fechaActualizacion(LocalDateTime.now())
                .build();
    }

    public Solicitud aprobar() {
        if (this.estado != SolicitudState.EN_PROCESO) {
            throw new DomainException("Solo se pueden aprobar solicitudes que estén EN_PROCESO");
        }
        return this.toBuilder()
                .estado(SolicitudState.APROBADA)
                .fechaActualizacion(LocalDateTime.now())
                .build();
    }

    public Solicitud rechazar() {
        if (this.estado != SolicitudState.EN_PROCESO && this.estado != SolicitudState.CREADA) {
            throw new DomainException("No se puede rechazar una solicitud que ya está finalizada");
        }
        return this.toBuilder()
                .estado(SolicitudState.RECHAZADA)
                .fechaActualizacion(LocalDateTime.now())
                .build();
    }
}
