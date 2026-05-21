package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.domain.exception.DomainException;
import java.util.HashMap;
import java.util.Map;

public class ExportStrategyFactory {
    
    // Flyweight Pattern: Cache stateless strategy instances to avoid redundant object instantiation
    private static final Map<String, ExportStrategy> strategies = new HashMap<>();

    static {
        strategies.put("CSV", new CsvExportStrategy());
        strategies.put("EXCEL", new ExcelExportStrategy());
        strategies.put("PDF", new PdfExportStrategy());
    }

    public static ExportStrategy getStrategy(String format) {
        if (format == null) {
            throw new DomainException("El formato de exportacion no puede ser nulo");
        }
        ExportStrategy strategy = strategies.get(format.toUpperCase());
        if (strategy == null) {
            throw new DomainException("Formato de exportacion no soportado: " + format);
        }
        return strategy;
    }
}
