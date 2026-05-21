package com.traceability.solicitudes.application.ports.out;

public interface NotificationPort {
    void enviarNotificacion(String destinatario, String asunto, String mensaje);
}
