package com.traceability.solicitudes.application.services;

import com.traceability.solicitudes.application.ports.out.NotificationPort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl {

    private final NotificationPort notificationPort;

    public NotificationServiceImpl(NotificationPort notificationPort) {
        this.notificationPort = notificationPort;
    }

    @Async("notificationTaskExecutor")
    public void enviarNotificacionAsync(String destinatario, String asunto, String mensaje) {
        notificationPort.enviarNotificacion(destinatario, asunto, mensaje);
    }
}
