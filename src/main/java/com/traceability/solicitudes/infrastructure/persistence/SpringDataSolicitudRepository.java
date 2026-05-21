package com.traceability.solicitudes.infrastructure.persistence;

import com.traceability.solicitudes.infrastructure.persistence.entity.SolicitudEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataSolicitudRepository extends JpaRepository<SolicitudEntity, String> {
}
