package com.traceability.solicitudes.infrastructure.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.File;
import java.io.FileInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "Archivos", description = "Endpoints para descargar archivos generados (Simulacion Supabase Bucket)")
public class FileController {

    private final String localPath;

    public FileController(@Value("${storage.local-path:./storage}") String localPath) {
        this.localPath = localPath;
    }

    @GetMapping("/download/{fileName:.+}")
    @Operation(summary = "Descargar un reporte exportado", description = "Permite la descarga directa del fichero generado en segundo plano")
    public ResponseEntity<InputStreamResource> descargarArchivo(@PathVariable String fileName) {
        try {
            File file = new File(localPath, fileName);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
            
            MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
            if (fileName.endsWith(".csv")) {
                mediaType = MediaType.parseMediaType("text/csv");
            } else if (fileName.endsWith(".pdf")) {
                mediaType = MediaType.APPLICATION_PDF;
            } else if (fileName.endsWith(".xls")) {
                mediaType = MediaType.parseMediaType("application/vnd.ms-excel");
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + file.getName())
                    .contentType(mediaType)
                    .contentLength(file.length())
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
