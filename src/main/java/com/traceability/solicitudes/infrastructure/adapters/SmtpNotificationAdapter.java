package com.traceability.solicitudes.infrastructure.adapters;

import com.traceability.solicitudes.application.ports.out.NotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SmtpNotificationAdapter implements NotificationPort {

    @Override
    public void enviarNotificacion(String destinatario, String asunto, String mensaje) {
        log.info("-------------------------------------------------------------------------");
        log.info("✉️  [MOCK SMTP MAIL ADAPTER] Sending Outbound Notification Asynchronously...");
        log.info("✉️  To: {}", destinatario);
        log.info("✉️  Subject: {}", asunto);
        log.info("✉️  Body: {}", mensaje);
        log.info("-------------------------------------------------------------------------");
        // Simulated execution latency to demonstrate async thread pool execution
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
