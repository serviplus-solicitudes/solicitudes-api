package com.traceability.solicitudes.infrastructure.storage;

import com.traceability.solicitudes.application.ports.out.FileStoragePort;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LocalFileStorageAdapter implements FileStoragePort {

    private final String localPath;

    public LocalFileStorageAdapter(@Value("${storage.local-path:./storage}") String localPath) {
        this.localPath = localPath;
        File dir = new File(localPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            log.info("Mock S3 Bucket Directory initialized at {}. Success: {}", localPath, created);
        }
    }

    @Override
    public String guardarArchivo(String nombreArchivo, InputStream contenido) {
        File targetFile = new File(localPath, nombreArchivo);
        try (FileOutputStream out = new FileOutputStream(targetFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = contenido.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            log.info("💾 File successfully written to Mock S3 Bucket: {}", targetFile.getAbsolutePath());
            return "/api/v1/files/download/" + nombreArchivo;
        } catch (Exception e) {
            log.error("❌ Failed to write file in local storage", e);
            throw new RuntimeException("Error al almacenar el archivo", e);
        }
    }
}
