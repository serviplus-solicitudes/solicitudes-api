package com.traceability.solicitudes.application.ports.in;

import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface SolicitudUseCase {
    Solicitud crearSolicitud(String usuarioId, String descripcion, BigDecimal monto);
    Optional<Solicitud> obtenerSolicitudPorId(String id);
    List<Solicitud> listarSolicitudes(int pagina, int tamaño);
    Solicitud cambiarEstado(String id, SolicitudState nuevoEstado);
}
