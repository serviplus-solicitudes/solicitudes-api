package com.traceability.solicitudes.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.traceability.solicitudes.application.ports.out.FileStoragePort;
import com.traceability.solicitudes.application.ports.out.SolicitudRepositoryPort;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExportServiceImplTest {

    @Mock
    private SolicitudRepositoryPort repositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    private ExportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ExportServiceImpl(repositoryPort, fileStoragePort);
    }

    @Test
    void should_export_asynchronously_and_return_file_path() throws Exception {
        // Arrange
        List<Solicitud> solicitudes = List.of(
                new Solicitud("sol-1", "usr-1", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null)
        );
        when(repositoryPort.buscarTodos(0, 1000)).thenReturn(solicitudes);
        when(fileStoragePort.guardarArchivo(any(String.class), any(InputStream.class))).thenReturn("/downloads/file.csv");

        // Act
        CompletableFuture<String> futureResult = service.solicitarExportacion("usr-1", "CSV", "");

        // Assert
        String result = futureResult.get(); // Blocks until complete (simulates async callback resolution)
        assertThat(result).isEqualTo("/downloads/file.csv");
        verify(repositoryPort, times(1)).buscarTodos(0, 1000);
        verify(fileStoragePort, times(1)).guardarArchivo(any(String.class), any(InputStream.class));
    }
}
