package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.domain.model.Solicitud;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;

public class CsvExportStrategy implements ExportStrategy {
    @Override
    public String getFormato() {
        return "CSV";
    }

    @Override
    public ByteArrayInputStream exportar(List<Solicitud> solicitudes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            writer.println("ID,UsuarioID,Descripcion,Monto,Estado,FechaCreacion");
            for (Solicitud s : solicitudes) {
                writer.printf("%s,%s,\"%s\",%s,%s,%s%n",
                        s.getId(),
                        s.getUsuarioId(),
                        s.getDescripcion().replace("\"", "\"\""),
                        s.getMonto(),
                        s.getEstado(),
                        s.getFechaCreacion());
            }
            writer.flush();
        }
        return new ByteArrayInputStream(out.toByteArray());
    }
}
