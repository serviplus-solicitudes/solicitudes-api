package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.domain.model.Solicitud;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;

public class ExcelExportStrategy implements ExportStrategy {
    @Override
    public String getFormato() {
        return "EXCEL";
    }

    @Override
    public ByteArrayInputStream exportar(List<Solicitud> solicitudes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            // Excel-compatible Tab Delimited structure
            writer.println("ID\tUsuario ID\tDescripcion\tMonto\tEstado\tFecha Creacion");
            for (Solicitud s : solicitudes) {
                writer.printf("%s\t%s\t%s\t%s\t%s\t%s%n",
                        s.getId(),
                        s.getUsuarioId(),
                        s.getDescripcion(),
                        s.getMonto(),
                        s.getEstado(),
                        s.getFechaCreacion());
            }
            writer.flush();
        }
        return new ByteArrayInputStream(out.toByteArray());
    }
}
