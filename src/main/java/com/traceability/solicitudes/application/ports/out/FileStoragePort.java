package com.traceability.solicitudes.application.ports.out;

import java.io.InputStream;

public interface FileStoragePort {
    String guardarArchivo(String nombreArchivo, InputStream contenido);
}
