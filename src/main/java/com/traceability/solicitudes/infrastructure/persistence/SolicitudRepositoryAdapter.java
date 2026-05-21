package com.traceability.solicitudes.infrastructure.persistence;

import com.traceability.solicitudes.application.ports.out.SolicitudRepositoryPort;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.infrastructure.persistence.entity.SolicitudEntity;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class SolicitudRepositoryAdapter implements SolicitudRepositoryPort {

    private final SpringDataSolicitudRepository jpaRepository;

    public SolicitudRepositoryAdapter(SpringDataSolicitudRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Solicitud guardar(Solicitud solicitud) {
        SolicitudEntity entity = toEntity(solicitud);
        SolicitudEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Solicitud> buscarPorId(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Solicitud> buscarTodos(int pagina, int tamaño) {
        return jpaRepository.findAll(PageRequest.of(pagina, tamaño))
                .getContent().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    // Mappers
    private SolicitudEntity toEntity(Solicitud d) {
        return SolicitudEntity.builder()
                .id(d.getId())
                .usuarioId(d.getUsuarioId())
                .descripcion(d.getDescripcion())
                .monto(d.getMonto())
                .estado(d.getEstado())
                .fechaCreacion(d.getFechaCreacion())
                .fechaActualizacion(d.getFechaActualizacion())
                .build();
    }

    private Solicitud toDomain(SolicitudEntity e) {
        return Solicitud.builder()
                .id(e.getId())
                .usuarioId(e.getUsuarioId())
                .descripcion(e.getDescripcion())
                .monto(e.getMonto())
                .estado(e.getEstado())
                .fechaCreacion(e.getFechaCreacion())
                .fechaActualizacion(e.getFechaActualizacion())
                .build();
    }
}
