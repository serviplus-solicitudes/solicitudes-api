package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.domain.model.Solicitud;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;

public class PdfExportStrategy implements ExportStrategy {
    @Override
    public String getFormato() {
        return "PDF";
    }

    @Override
    public ByteArrayInputStream exportar(List<Solicitud> solicitudes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            writer.println("=========================================================================");
            writer.println("                      REPORTE DE SOLICITUDES - TRACEABILITY              ");
            writer.println("=========================================================================");
            writer.println(String.format("| %-36s | %-10s | %-12s | %-10s |", "ID Solicitud", "Usuario ID", "Monto", "Estado"));
            writer.println("-------------------------------------------------------------------------");
            for (Solicitud s : solicitudes) {
                writer.println(String.format("| %-36s | %-10s | %-12s | %-10s |",
                        s.getId(),
                        s.getUsuarioId(),
                        s.getMonto().toString(),
                        s.getEstado().toString()));
            }
            writer.println("=========================================================================");
            writer.flush();
        }
        return new ByteArrayInputStream(out.toByteArray());
    }
}
