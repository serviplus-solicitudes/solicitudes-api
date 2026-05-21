package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.application.ports.in.ExportUseCase;
import com.traceability.solicitudes.application.ports.out.FileStoragePort;
import com.traceability.solicitudes.application.ports.out.SolicitudRepositoryPort;
import com.traceability.solicitudes.domain.model.Solicitud;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ExportServiceImpl implements ExportUseCase {

    private final SolicitudRepositoryPort repositoryPort;
    private final FileStoragePort fileStoragePort;

    public ExportServiceImpl(SolicitudRepositoryPort repositoryPort, FileStoragePort fileStoragePort) {
        this.repositoryPort = repositoryPort;
        this.fileStoragePort = fileStoragePort;
    }

    @Override
    @Async("exportTaskExecutor")
    public CompletableFuture<String> solicitarExportacion(String usuarioId, String formato, String filtros) {
        // Fetch all solicitudes (paging not applied for massive exports HU-06)
        List<Solicitud> solicitudes = repositoryPort.buscarTodos(0, 1000);
        
        // Factory Method / Strategy / Flyweight selection
        ExportStrategy strategy = ExportStrategyFactory.getStrategy(formato);
        
        // Perform heavy formatting strategy
        ByteArrayInputStream content = strategy.exportar(solicitudes);
        
        // Define file name
        String fileName = String.format("export_%s_%s.%s", 
                usuarioId, 
                UUID.randomUUID().toString().substring(0, 8), 
                formato.toLowerCase());
        
        // Persist file metadata and binary payload in mocked Supabase storage
        String fileUrl = fileStoragePort.guardarArchivo(fileName, content);
        
        // Return asynchronously
        return CompletableFuture.completedFuture(fileUrl);
    }
}
