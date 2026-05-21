package com.traceability.solicitudes.application.ports.out;

import com.traceability.solicitudes.domain.model.Solicitud;
import java.util.List;
import java.util.Optional;

public interface SolicitudRepositoryPort {
    Solicitud guardar(Solicitud solicitud);
    Optional<Solicitud> buscarPorId(String id);
    List<Solicitud> buscarTodos(int pagina, int tamaño);
}
