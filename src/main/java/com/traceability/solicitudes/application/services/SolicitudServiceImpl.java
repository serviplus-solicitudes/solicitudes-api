package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.application.ports.in.SolicitudUseCase;
import com.traceability.solicitudes.application.ports.out.SolicitudRepositoryPort;
import com.traceability.solicitudes.domain.exception.DomainException;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitudServiceImpl implements SolicitudUseCase {

    private final SolicitudRepositoryPort repositoryPort;

    public SolicitudServiceImpl(SolicitudRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public Solicitud crearSolicitud(String usuarioId, String descripcion, BigDecimal monto) {
        Solicitud solicitud = Solicitud.builder()
                .id(UUID.randomUUID().toString())
                .usuarioId(usuarioId)
                .descripcion(descripcion)
                .monto(monto)
                .estado(SolicitudState.CREADA)
                .build();
        return repositoryPort.guardar(solicitud);
    }

    @Override
    @Cacheable(value = "solicitudes", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Solicitud> obtenerSolicitudPorId(String id) {
        return repositoryPort.buscarPorId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Solicitud> listarSolicitudes(int pagina, int tamaño) {
        return repositoryPort.buscarTodos(pagina, tamaño);
    }

    @Override
    @Transactional
    @CacheEvict(value = "solicitudes", key = "#id")
    public Solicitud cambiarEstado(String id, SolicitudState nuevoEstado) {
        Solicitud existente = repositoryPort.buscarPorId(id)
                .orElseThrow(() -> new DomainException("La solicitud con ID " + id + " no existe"));
        
        Solicitud actualizada;
        switch (nuevoEstado) {
            case EN_PROCESO:
                actualizada = existente.iniciarProcesamiento();
                break;
            case APROBADA:
                actualizada = existente.aprobar();
                break;
            case RECHAZADA:
                actualizada = existente.rechazar();
                break;
            default:
                throw new DomainException("Transicion de estado no soportada");
        }
        
        return repositoryPort.guardar(actualizada);
    }
}
