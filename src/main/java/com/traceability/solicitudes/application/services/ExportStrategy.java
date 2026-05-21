package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.domain.model.Solicitud;
import java.io.ByteArrayInputStream;
import java.util.List;

public interface ExportStrategy {
    String getFormato();
    ByteArrayInputStream exportar(List<Solicitud> solicitudes);
}
